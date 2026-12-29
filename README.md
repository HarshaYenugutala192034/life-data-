# LifeData

LifeData is a personal analytics dashboard with a Java DSA engine, a React interface and MongoDB persistence. It also retains the original Java console application.

## Requirements

- JDK 17 or newer and Maven 3.9+
- Node.js 20+ and npm
- A running MongoDB Community server or an accessible MongoDB Atlas deployment
- MongoDB Compass is optional and lets you view and edit the database

## Run locally on Windows

Open PowerShell in the project folder.

1. Start your local MongoDB server, or use an Atlas connection string as described below.
2. Start the Java backend in the first terminal.

   ```powershell
   $env:MONGODB_URI = "mongodb://localhost:27017"
   $env:MONGODB_DATABASE = "lifedata"
   $env:LIFEDATA_SEED = "true"
   mvn compile exec:java
   ```

   The seed option copies the sample activities, notes and sensors into each empty collection. After the first run, stop the backend with Ctrl+C and remove the seed setting before starting it again.

   ```powershell
   Remove-Item Env:LIFEDATA_SEED
   ```

3. Open a second terminal in the project folder and start the frontend.

   ```powershell
   Set-Location frontend
   npm install
   npm run dev
   ```

4. Open the address printed by Vite, normally [http://localhost:5173](http://localhost:5173). The Java API runs at [http://127.0.0.1:8080/api/health](http://127.0.0.1:8080/api/health).
5. Open **Personal Data** to add, edit or delete records. The dashboard and algorithm queries read the latest records from MongoDB.

The environment variables apply to the terminal where they are set. Set them again in a new backend terminal when needed. Keep connection strings private.

If port 8080 is already in use, set `LIFEDATA_API_PORT` to another port such as `8081` in both the backend and frontend terminals before starting their respective commands. Restart Vite after changing the setting.

## Connect in MongoDB Compass

### Local MongoDB

1. Install and start MongoDB Community Server. Compass is a client and does not start the server.
2. Open Compass and select **Add New Connection**.
3. Enter `mongodb://localhost:27017` and select **Connect**.
4. Run the backend with the local settings above and seed the sample records.
5. Refresh the database list in Compass. Open **lifedata**, then **activities**, **notes** or **sensors**.

### MongoDB Atlas

1. Use an Atlas deployment with a database user and access from your computer already configured. Follow the [Atlas connection guide](https://www.mongodb.com/docs/atlas/connect-to-database-deployment/) if you need to prepare the deployment.
2. In Atlas, open your cluster and select **Connect**. Choose **MongoDB Compass** and copy the connection string, or use the option to open Compass.
3. In Compass, paste the string into **Add New Connection**, supply your database credentials as requested and select **Connect**.
4. In Atlas, choose the driver connection option and select **Java**. Copy the connection string and substitute your database username and password. Use that same deployment for the backend.
5. In the backend terminal, set the URI and database name, then run the backend.

   ```powershell
   $env:MONGODB_URI = 'mongodb+srv://<username>:<password>@<cluster>/'
   $env:MONGODB_DATABASE = "lifedata"
   $env:LIFEDATA_SEED = "true"
   mvn compile exec:java
   ```

   Replace the placeholders with the URI from Atlas. Remove `LIFEDATA_SEED` after the initial seed. Refresh Compass to see the collections. See the [Compass connection instructions](https://www.mongodb.com/docs/compass/connect/) and [Java driver connection guide](https://www.mongodb.com/docs/drivers/java/sync/current/connection/mongoclient/).

## Storage and API

The default database name is `lifedata`. The default URI is `mongodb://localhost:27017`. MongoDB documents use an integer `_id`, exposed as `id` in API responses. If editing documents in Compass, retain the integer ID and the field types used by existing documents.

| Collection | Fields besides `_id` |
| --- | --- |
| activities | date, name, category, durationMin, calories, intensity, notes |
| notes | date, title, body |
| sensors | timestamp, sensorName, value, unit, status |

The pipeline graph and scheduling constraints still come from `data/pipeline.txt` and `data/constraints.txt`. The sample personal records in `data/` are used only for seeding or file mode.

| Endpoint | Purpose |
| --- | --- |
| GET /api/health | Backend and storage mode |
| GET /api/data | Current records and dashboard summary |
| POST /api/records/{collection} | Create a record |
| PUT /api/records/{collection}/{id} | Replace a record |
| DELETE /api/records/{collection}/{id} | Delete a record |
| GET /api/module1/search | Pattern search |
| GET /api/module2/analyze | Suffix structures |
| GET /api/module3/analyze | Dynamic programming |
| GET /api/module4/analyze | Network flow |
| GET /api/module5/analyze | NP-completeness and approximation |
| GET /api/module6/analyze | Randomized and parallel algorithms |
| GET /api/tests | Built-in engine tests |
| GET /api/system/citation-flow | Illustrative citation flow graph |
| GET /api/system/fuzzy | Edit-distance matching for a word and comma-separated candidates |

POST and PUT accept JSON with the fields in the table. The frontend uses Vite's `/api` proxy to reach the Java server. The server listens on the local machine.

## Run without MongoDB

For a read-only demo using the bundled text files, set the following in the backend terminal.

```powershell
$env:LIFEDATA_STORAGE = "file"
mvn compile exec:java
```

Remove `LIFEDATA_STORAGE` to return to MongoDB mode. The console entry point is `main.LifeDataMain`. To run it with Maven, use `mvn compile exec:java "-Dexec.mainClass=main.LifeDataMain"`.

## Project structure

- `src/main` contains the console, HTTP API, file loader and verification runner.
- `src/storage` contains MongoDB persistence and storage selection.
- `src/model` contains personal records and example graph models.
- `src/module1_string` through `src/module6_randomized` contain the six algorithm families.
- `src/util` contains custom data structures and JSON helpers.
- `frontend/src` contains the React dashboard, module pages, record forms and study guide.
- `data` contains sample records and algorithm inputs.

The algorithm modules and custom utilities avoid `java.util.*`. The HTTP and storage layers use standard Java and MongoDB libraries.

The System Lab covers the syllabus query families. String algorithms and suffix structures share syllabus Module 2. The original API paths retain their existing numbering.

## Verify

```powershell
mvn compile exec:java "-Dexec.mainClass=main.VerifyLifeData"
Set-Location frontend
npm run build
```

The Java verification starts a temporary local API using sample files, checks all endpoints and runs the built-in tests. It does not require MongoDB. To verify persistence, create a record in the dashboard and refresh the corresponding Compass collection.

## Wikipedia excerpts

Modules 1 and 2 include a small Hindi and Kannada corpus for text experiments. The excerpts are from the Wikipedia contributor articles [भारत](https://hi.wikipedia.org/wiki/भारत) and [ಭಾರತ](https://kn.wikipedia.org/wiki/ಭಾರತ), available under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). The article histories identify contributors. You can also paste your own text into the module controls. The Java algorithms report positions in UTF-16 code units.
