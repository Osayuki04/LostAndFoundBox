# Lost and Found Box

A Java 21 application for managing a university lost property desk. It has a Swing GUI, a MySQL database accessed through JDBC, and a RESTful web service.

Author: Osayuki (2463526)

## What is in this submission

| Deliverable | Location |
|---|---|
| Java source code | `src/lostandfound/` |
| JUnit 5 tests (44 tests) | `test/lostandfound/` |
| Javadoc HTML documentation | `docs/javadoc/index.html` |
| UML class diagram | `docs/uml-class-diagram.png` |
| Project report (PDF) | `docs/Project_Report.pdf` |
| MySQL script (create + populate) | `database/lostandfound.sql` |
| Screenshots of the database, CRUD operations, API and GUI | `docs/screenshots/` (in the submission zip) and the report appendices |
| REST API samples (real requests and responses) | `docs/API_Samples.docx` and `requests.http` |
| Libraries (JDBC driver, JUnit) | `lib/` |

## Package structure

```
lostandfound.model             Item (abstract), Location, Person, Claim
lostandfound.model.items       Electronics, Jewellery, Keys, Document, Clothing, Bag, Accessory, Other
lostandfound.service           LostAndFoundBox (business logic)
lostandfound.repository        ItemRepository, ClaimRepository (interfaces) + in-memory versions
lostandfound.repository.mysql  MySQL/JDBC versions, DatabaseConnection, ConnectionTest
lostandfound.api               ApiServer, ItemHandler, ClaimHandler, JsonHelper, ApiResponse
lostandfound.gui               Main, LostAndFoundGui (Swing)
lostandfound.exception         ItemNotFoundException, DatabaseException
```

## How to run it

1. Create the tables by running `database/lostandfound.sql` in your MySQL database. You can use phpMyAdmin's Import tab or the `mysql` client.
2. Copy `db.properties.example` to `db.properties` and fill in your database URL, username and password. `db.properties` is kept out of Git on purpose.
3. Open the folder in VS Code with the Java Extension Pack. The `.vscode/settings.json` file already adds `src`, `test` and the jars in `lib/`.
4. Run the program you want:
   - **GUI:** `lostandfound.gui.Main`. If the database can't be reached, it offers to use offline demo data instead.
   - **REST API:** `lostandfound.api.ApiServer`. It listens on `http://localhost:8080`. To use another port, pass it as an argument, for example `8081`.
   - **Connection check:** `lostandfound.repository.mysql.ConnectionTest`.

The university MySQL server (`mi-linux.wlv.ac.uk`) can only be reached on the campus network or through the university VPN. Turn off other VPNs, such as Cloudflare WARP, before connecting.

### Command line

```bash
javac -d bin -cp "lib/*" $(find src test -name "*.java")
java -cp "bin;lib/*" lostandfound.gui.Main
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute -cp bin --scan-classpath
javadoc -d docs/javadoc -sourcepath src -subpackages lostandfound -cp "lib/*" -author -version
```

On macOS or Linux, use `:` instead of `;` in the classpath.

## REST endpoints

| Method | Path | Description |
|---|---|---|
| GET | `/items` | List all items |
| GET | `/items/{id}` | Get one item |
| POST | `/items` | Create an item |
| PUT | `/items/{id}` | Update an item's description |
| DELETE | `/items/{id}` | Delete an item |
| GET | `/claims` | List all claims |
| POST | `/claims` | Claim an item |
