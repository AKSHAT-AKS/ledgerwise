import csv
from playwright.sync_api import sync_playwright, expect
with sync_playwright() as p:
    browser = p.chromium.launch()
    page = browser.new_page(accept_downloads=True)
    errors = []
    page.on("pageerror", lambda error: errors.append(str(error)))
    response = page.goto("http://127.0.0.1:8765/")
    assert response is not None and response.status == 200
    expect(page).to_have_title("LedgerWise — interactive sandbox")
    expect(page.get_by_role("heading", name="LedgerWise", exact=True)).to_be_visible()
    expect(page.get_by_text("Independent browser sandbox.", exact=True)).to_be_visible()
    expect(page.locator("#rows tr")).to_have_count(5)
    expect(page.locator("#stats")).to_contain_text("20,101")
    page.locator("#entry [name=label]").fill("Sample regression test")
    page.locator("#entry [name=amount]").fill("42.50")
    page.locator("#entry [name=category]").select_option("Food")
    page.locator("#entry button[type=submit], #entry button:not([type])").click()
    expect(page.locator("#rows")).to_contain_text("Sample regression test")
    row = page.locator("#rows tr").filter(has_text="Sample regression test")
    row.get_by_role("button", name="Edit").click()
    page.locator("#entry [name=amount]").fill("55.00")
    page.locator("#entry button:not([type])").click()
    expect(row).to_contain_text("55.00")
    page.locator("#query").fill("Sample regression test")
    expect(page.locator("#rows tr")).to_have_count(1)
    with page.expect_download() as download:
        page.locator("#export").click()
    assert download.value.suggested_filename.endswith(".csv")
    row.get_by_role("button", name="Delete").click()
    expect(page.locator("#rows")).to_contain_text("No matching")
    page.locator("#reset").click()
    expect(page.locator("#rows tr")).to_have_count(5)
    # Parse the downloaded CSV to verify formula neutralization and quoting.
    for label in ['=1+1', '+1+1', '-1+1', '@SUM(1,2)', 'Sample, "quoted"']:
        page.locator("#entry [name=label]").fill(label)
        page.locator("#entry [name=amount]").fill("12.34")
        page.locator("#entry [name=category]").select_option("Food")
        page.locator("#entry button:not([type])").click()
        expect(page.locator("#rows")).to_contain_text(label)
    with page.expect_download() as security_download:
        page.locator("#export").click()
    with open(security_download.value.path(), encoding="utf-8", newline="") as csv_file:
        exported = list(csv.DictReader(csv_file))
    descriptions = {record["Description"]: record["Amount"] for record in exported}
    for label in ['=1+1', '+1+1', '-1+1', '@SUM(1,2)']:
        assert descriptions.get("'" + label) == "12.34", descriptions
        assert label not in descriptions, descriptions
    assert descriptions.get('Sample, "quoted"') == "12.34", descriptions
    page.locator("#reset").click()
    # Reloading the root must restore the synthetic seed, not persist edits.
    page.locator("#rows tr").filter(has_text="Groceries").get_by_role("button", name="Delete").click()
    expect(page.locator("#rows tr")).to_have_count(4)
    page.reload()
    expect(page.locator("#rows tr")).to_have_count(5)
    expect(page.locator("#rows")).to_contain_text("Groceries")
    # The responsive demo must remain usable without horizontal page overflow.
    page.set_viewport_size({"width": 390, "height": 844})
    page.reload()
    expect(page.get_by_role("heading", name="LedgerWise", exact=True)).to_be_visible()
    expect(page.locator("#entry button").first).to_be_visible()
    assert page.evaluate("document.documentElement.scrollWidth <= window.innerWidth"), "Mobile page overflows horizontally"
    assert not errors, errors
    browser.close()
