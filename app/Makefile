c.PHONY: build run test clean all

# Build with JavaFX
build:
	export PATH_TO_FX="$PWD/javafx-sdk-21.0.2/lib" && \
	mvn clean package

# Run tests with JavaFX
test:
	export PATH_TO_FX="$PWD/javafx-sdk-21.0.2/lib" && \
	mvn test -Dtestfx.robot=glass -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw

# Run the application
run:
	export PATH_TO_FX="$(PWD)/javafx-sdk-21.0.2/lib" && \
	java --module-path "$$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml -Dprism.order=sw -jar target/courier-app-1.0-SNAPSHOT.jar

# Clean the build artifacts
clean:
	mvn clean

# Build and run
all: build run