"""Smoke checks for a running practice using temporary records and the Mailpit API."""
import argparse
from http.client import HTTPConnection
import json
import re
import time
from urllib.parse import urlencode, urlsplit
from uuid import uuid4
from xml.etree import ElementTree

JSON = "application/json"
XML = "application/xml"


class Application:
    def __init__(self, base):
        self.base = urlsplit(base)

    def request(self, method, path, expected=200, body=None, headers=None):
        connection = HTTPConnection(self.base.hostname, self.base.port, timeout=10)
        try:
            connection.request(method, self.base.path.rstrip("/") + path, body, headers or {})
            response = connection.getresponse()
            text = response.read().decode("utf-8")
            assert response.status == expected, (method, path, expected, response.status, text[:800])
            return text, response.headers
        finally:
            connection.close()


def css(app):
    body, _ = app.request("GET", "/catalog.css")
    assert "border-collapse" in body


def forms(app, spring):
    css(app)
    car_form = "/cars/form" if spring else "/cars?action=new"
    repair_form = "/repairs/form" if spring else "/repairs?action=new"
    car_save = "/cars/save" if spring else "/cars"
    repair_save = "/repairs/save" if spring else "/repairs"
    plate = "TEST" + uuid4().hex[:8].upper()

    def submit(path, values, expected=302):
        return app.request("POST", path, expected, urlencode(values),
                           {"Content-Type": "application/x-www-form-urlencoded"})

    def find_id(collection, marker):
        document, _ = app.request("GET", collection)
        row = next(row for row in document.split("<tr>") if marker in row)
        return re.search(r'name="id" value="(\d+)"', row)[1]

    app.request("GET", car_form)
    car = dict(plate=plate, make="Lada", model="Vesta", ownerName="Тестовый клиент")
    submit(car_save, car)
    car_id = find_id("/cars", plate)

    document, _ = app.request("GET", "/cars/form?id=" + car_id if spring
                               else "/cars?action=edit&id=" + car_id)
    assert plate in document
    submit(car_save, dict(car, id=car_id, model="Granta"))
    assert "Granta" in app.request("GET", "/cars")[0]

    app.request("GET", repair_form)
    title = "Проверка " + plate
    repair = dict(carId=car_id, title=title, description="Проверка", status="NEW")
    submit(repair_save, repair)
    repair_id = find_id("/repairs", title)
    assert "Проверка" in app.request("GET", "/repairs/form?id=" + repair_id if spring
                                     else "/repairs?action=edit&id=" + repair_id)[0]
    submit(repair_save, dict(repair, id=repair_id, status="IN_PROGRESS"))
    assert "В работе" in app.request("GET", "/repairs")[0]
    delete_car = "/cars/delete" if spring else "/cars"
    delete_repair = "/repairs/delete" if spring else "/repairs"
    submit(delete_car, {"id": car_id, "action": "delete"}, 409)
    submit(delete_repair, {"id": repair_id, "action": "delete"})
    submit(delete_car, {"id": car_id, "action": "delete"})
    assert plate not in app.request("GET", "/cars")[0]
    assert title not in app.request("GET", "/repairs")[0]
    print("Forms, CSS, CRUD for both entities, and foreign-key protection: OK")


def rest(app, mailpit):
    def api(method, path, code=200, body=None, input_type=JSON, accept=JSON):
        headers = {"Accept": accept}
        if body is not None:
            headers["Content-Type"] = input_type
            body = (json.dumps(body, ensure_ascii=False) if input_type == JSON else body).encode("utf-8")
        text, response_headers = app.request(method, "/api" + path, code, body, headers)
        if not text:
            return None, response_headers
        assert response_headers["Content-Type"].split(";")[0] == accept
        if accept == JSON:
            return json.loads(text), response_headers
        assert '<?xml-stylesheet type="text/xsl" href="/autoservice/catalog.xsl"?>' in text
        return ElementTree.fromstring(text), response_headers

    style, _ = app.request("GET", "/catalog.xsl")
    assert ElementTree.fromstring(style).tag == "{http://www.w3.org/1999/XSL/Transform}stylesheet"
    suffix = uuid4().hex[:8].upper()
    plate = "API" + suffix
    car_payload = dict(plate=plate, make="Lada", model="Vesta", ownerName="Тестовый клиент")
    car, headers = api("POST", "/cars", 201, car_payload)
    car_id = car["id"]
    car_path = f"/cars/{car_id}"
    assert headers["Location"].endswith(car_path)
    assert any(item["id"] == car_id for item in api("GET", "/cars")[0]["items"])
    assert api("GET", "/cars", accept=XML)[0].find(f"./car[id='{car_id}']") is not None
    assert api("GET", car_path, accept=XML)[0].findtext("plate") == plate

    car_xml = f"<car><plate>{plate}</plate><make>Lada</make><model>Granta</model><ownerName>Тест</ownerName></car>"
    car, _ = api("PUT", car_path, body=car_xml, input_type=XML)
    assert car["model"] == "Granta"
    api("POST", "/cars", 409, car_payload, accept=XML)
    api("POST", "/cars", 400, dict(car_payload, make=""))

    title = "Ремонт " + suffix
    repair_xml = f"<repair><carId>{car_id}</carId><title>{title}</title><description>Проверка</description><status>NEW</status></repair>"
    repair, _ = api("POST", "/repairs", 201, repair_xml, XML, XML)
    repair_id = int(repair.findtext("id"))
    repair_path = f"/repairs/{repair_id}"
    assert api("GET", "/repairs", accept=XML)[0].find(f"./repair[id='{repair_id}']") is not None
    assert api("GET", repair_path)[0]["carId"] == car_id
    browser_accept = "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"
    for path, marker in (("/cars", plate), (car_path, plate), ("/repairs", title), (repair_path, title)):
        html, headers = app.request("GET", "/api" + path, headers={"Accept": browser_accept})
        assert headers["Content-Type"].lower().startswith("text/html")
        assert "Accept" in headers["Vary"]
        assert marker in html and "<h1>" in html
        assert '/autoservice/api/cars' in html and '/autoservice/api/repairs' in html
        if path == repair_path:
            assert f'href="/autoservice/api{car_path}"' in html
    update = dict(carId=car_id, title=title, description="Работа выполнена", status="COMPLETED")
    repair, _ = api("PUT", repair_path, body=update, accept=XML)
    assert repair.findtext("status") == "COMPLETED"
    api("PUT", repair_path, body=dict(update, description="Работа проверена"))
    api("DELETE", car_path, 409)
    api("DELETE", repair_path, 204, accept=XML)
    api("DELETE", car_path, 204)
    api("GET", repair_path, 404, accept=XML)
    api("GET", car_path, 404)
    print("REST CRUD, JSON/XML input and output, XML stylesheet PI, and browser HTML via XSLT: OK")

    if mailpit is not None:
        subject = f"Ремонт по заявке № {repair_id} завершён"
        query = urlencode({"query": f'subject:"{subject}"'})
        deadline = time.monotonic() + 20
        while time.monotonic() < deadline:
            audit, _ = app.request("GET", "/audit")
            matches = json.loads(mailpit.request("GET", "/api/v1/search?" + query)[0])
            messages = [message for message in matches["messages"] or [] if message["Subject"] == subject]
            if audit.count(plate) >= 4 and audit.count(title) >= 6 and messages:
                break
            time.sleep(0.3)
        assert audit.count(plate) == 4 and audit.count(title) == 6, "Missing or unexpected audit snapshots"
        for operation in ("INSERT", "UPDATE", "DELETE"):
            assert f">{operation}<" in audit
        assert len(messages) == 1, f"Expected exactly one email, got {len(messages)}"
        message = json.loads(mailpit.request("GET", f'/api/v1/message/{messages[0]["ID"]}')[0])
        assert title in message["Text"]
        assert [recipient["Address"] for recipient in message["To"]] == ["dispatcher@example.test"]
        print("JMS audit, snapshots, rollback of rejected writes, and one SMTP completion email: OK")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("practice", choices=("1", "2", "3", "4"))
    parser.add_argument("base_url")
    parser.add_argument("--mailpit-url", default="http://127.0.0.1:8025")
    args = parser.parse_args()
    app = Application(args.base_url)
    if args.practice in ("1", "2"):
        forms(app, spring=args.practice == "2")
        app.request("GET", "/api/cars", 404)
    else:
        mailpit = Application(args.mailpit_url) if args.practice == "4" else None
        if mailpit is not None:
            mailpit.request("GET", "/api/v1/info")
        rest(app, mailpit)
    if args.practice in ("1", "3"):
        app.request("GET", "/audit", 404)


if __name__ == "__main__":
    main()
