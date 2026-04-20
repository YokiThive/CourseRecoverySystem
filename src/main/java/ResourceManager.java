import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ResourceManager {
    private static final Path PROJECT_DATA_DIR = Paths.get("src", "main", "data");
    private static final Path FALLBACK_DATA_DIR = Paths.get("data");
    private static final Path PROJECT_RESOURCES_DIR = Paths.get("src", "main", "resources");

    private static Path resolveDataDirectory() {
        if (Files.isDirectory(PROJECT_DATA_DIR)) {
            return PROJECT_DATA_DIR.toAbsolutePath().normalize();
        }

        Path fallbackPath = FALLBACK_DATA_DIR.toAbsolutePath().normalize();
        try {
            Files.createDirectories(fallbackPath);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to create data directory: " + fallbackPath, e);
        }
        return fallbackPath;
    }

    private static String resolveDataFilePath(String fileName) {
        return resolveDataDirectory().resolve(fileName).toString();
    }

    private static String resolveClasspathResourcePath(String resourceName) {
        URL resource = ResourceManager.class.getClassLoader().getResource(resourceName);
        if (resource != null) {
            try {
                return Paths.get(resource.toURI()).toString();
            } catch (URISyntaxException | IllegalArgumentException e) {
                return new File(resource.getPath()).getPath();
            }
        }

        Path fallbackResource = PROJECT_RESOURCES_DIR.resolve(resourceName).toAbsolutePath().normalize();
        if (Files.exists(fallbackResource)) {
            return fallbackResource.toString();
        }

        throw new IllegalStateException("Required resource not found: " + resourceName);
    }

    public static String getDataDirectoryPath() {
        return resolveDataDirectory().toString();
    }

    public static String getStudentDataPath() {
        return resolveDataFilePath("student_information_test.txt");
    }

    public static String getUserDataPath() {
        return resolveDataFilePath("user_account.txt");
    }

    public static String getRecoveryPlanPath(){
        Path recoveryPlanDirectory = resolveDataDirectory().resolve("recovery_plans");
        try {
            Files.createDirectories(recoveryPlanDirectory);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to create recovery plan directory: " + recoveryPlanDirectory, e);
        }
        return recoveryPlanDirectory.toString() + File.separator;
    }

    public static String getRecoveryPdfPath(String studentID) {
        return resolveDataDirectory().resolve("RecoveryPlan_" + studentID + ".pdf").toString();
    }

    public static String getCourseDataPath() {
        return resolveClasspathResourcePath("course_information_test.txt");
    }

    public static String getGradeDataPath(){
        return resolveClasspathResourcePath("student_grade_test.csv");
    }

    public static String getDefaultLogoDataPath(){
        return resolveClasspathResourcePath("defaultLogo.png");
    }

    public static String getDefultLogoDataPath(){
        return getDefaultLogoDataPath();
    }
}
