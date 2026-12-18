# HRIS Attendance Module

A Java Swing desktop application for tracking employee Time-In and Time-Out logs with permanent SQLite database persistence and CSV export.

## Group Members
- Icon D. Abayabay
- Gabino C. Cuadra II
- Jeun Andrie Bernadas

## Prerequisites
- **Java JDK 21** (or newer)
- Required runtime `.jar` files placed directly inside the `lib/` folder *(do **NOT** download `-javadoc.jar` or `-sources.jar`)*:
  1. **`sqlite-jdbc-3.55.0.0.jar`** (~13–15 MB)  
     Download: https://central.sonatype.com/artifact/org.xerial/sqlite-jdbc/3.55.0.0
  2. **`slf4j-nop-2.0.20.jar`** (~4–6 KB)  
     Download: https://central.sonatype.com/artifact/org.slf4j/slf4j-nop/2.0.20
  3. *(Optional)* **`slf4j-api-2.0.20.jar`** (~65–70 KB)  
     Download: https://central.sonatype.com/artifact/org.slf4j/slf4j-api/2.0.20

## Folder Structure
- `lib/` — the runtime `.jar` files listed above
- `database/hris.db` — SQLite database file (auto-created on first run if missing)
- `bin/` — compiled `.class` files
- `docs/` — generated Javadoc HTML (`docs/index.html`)

## How to Compile & Run (Windows)

Open **PowerShell** (or **Command Prompt**) inside the project root folder and run:

### 1. Compile (PowerShell)
```powershell
javac -cp "lib/*" -d bin (Get-ChildItem -Path . -Recurse -Filter *.java | Where-Object { $_.FullName -notmatch '\\bin\\|\\docs\\' }).FullName
```

### 2. Run (PowerShell or CMD)
```powershell
java --enable-native-access=ALL-UNNAMED -cp "bin;lib/*" app.Main
```

*(If `bin/` is already compiled, you only need to run step 2.)*

## Javadoc Documentation
- **View:** Open `docs/index.html` in any web browser.
- **Regenerate (PowerShell):**
```powershell
$files = (Get-ChildItem -Path . -Recurse -Filter *.java | Where-Object { $_.FullName -notmatch '\\bin\\|\\docs\\' }).FullName
javadoc -d docs -Xdoclint:none -cp "bin;lib/*" -sourcepath . $files
```

## Troubleshooting
- **`No suitable driver found for jdbc:sqlite:database/hris.db`**: Make sure `sqlite-jdbc-3.55.0.0.jar` is directly inside `lib/` and is the plain runtime `.jar` (~14 MB), **not** `-javadoc.jar` or `-sources.jar`.
- **Empty employee list on launch**: Copy a populated `hris.db` file into `database/` (the app creates an empty schema if no database exists).
- **Downloads blocked by network/firewall**: Download the `.jar` files manually in your browser from the Maven Central links above and move them into `lib/`.