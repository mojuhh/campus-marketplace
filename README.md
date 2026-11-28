# Campus Marketplace

A JavaFX e-commerce application organized into three layers:
- `com.campusmarketplace.ui`: JavaFX views, components, and scene navigation
- `com.campusmarketplace.bl`: Domain models, controllers, repositories, and payment strategies
- `com.campusmarketplace.db`: Data access objects and local persistent storage

## Run (JDK 25+ and Maven)

```powershell
mvn javafx:run
```

The app stores local runtime data in `data/campus_marketplace.db`; this file is excluded from Git.
