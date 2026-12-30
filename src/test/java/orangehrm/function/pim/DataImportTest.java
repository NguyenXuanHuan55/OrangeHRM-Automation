package orangehrm.function.pim;

import api.core.ApiRequest;
import io.qameta.allure.Feature;
import orangehrm.UiBaseTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.TestNames;
import utils.UploadFiles;

import java.util.List;

@Feature("PIM: data import")
public class DataImportTest extends UiBaseTest {
    private static final String HEADER = "first_name,middle_name,last_name,employee_id,other_id,driver's_license_no,license_expiry_date,"
            + "gender,marital_status,nationality,date_of_birth,address_street_1,address_street_2,city,state/province,zip/postal_code,country,"
            + "home_telephone,mobile,work_telephone,work_email,other_email\n";

    @BeforeMethod(alwaysRun = true)
    public void openScreen() {
        page.openScreen("pim/pimCsvImport");
    }

    private static String line(String first, String last, String id) {
        return first + ",," + last + "," + id + ",,,,,,,,,,,,,,,,,,\n";
    }

    private void deleteLater(String id) {
        cleanup.add(() -> pim().employees().deleteAll(pim().employees().list("employeeId", id).column("empNumber")));
    }

    @Test(description = "PIM-055 The dialog counts the imported lines and names the ones that failed")
    public void importFile() {
        String id = TestNames.id();
        deleteLater(id);
        page.attach("Select File", UploadFiles.withText("people.csv", HEADER + line("Auto" + id, "Imported", id) + line("", "NoFirstName", "")));
        page.clickButton("Upload");
        String dialog = page.dialogText();
        verifyTrue(dialog.contains("1 Record Successfully Imported"), "dialog: " + dialog);
        verifyTrue(dialog.contains("1 Record Failed to Import"), "dialog: " + dialog);
        verifyTrue(dialog.contains("3"), "The dialog names line 3: " + dialog);
        page.clickButton("Ok");
        page.openScreen("pim/viewEmployeeList");
        page.enter("Employee Id", id);
        page.search();
        verifyEquals(page.column("Id"), List.of(id), "imported employee in the list");
    }

    @Test(description = "PIM-056 A file must be chosen, and it must be a CSV file")
    public void unsuitableFiles() {
        page.clickButton("Upload");
        verifyError("Select File", "Required");
        page.attach("Select File", UploadFiles.PDF);
        verifyError("Select File", "File type not allowed");
    }

    @Test(description = "PIM-057 A CSV file without the columns of the sample is refused")
    public void wrongColumns() {
        page.attach("Select File", UploadFiles.withText("wrong.csv", "a,b\n1,2\n"));
        page.clickButton("Upload");
        verifyEquals(page.toast(), "The CSV File Is Not Valid", "toast");
    }

    @Test(description = "PIM-058 The sample file can be downloaded and has the columns the import expects")
    public void sample() {
        String sample = ApiRequest.page(admin(), "pim/sampleCsvDownload").send().text();
        verifyEquals(sample.lines().findFirst().orElse(""), HEADER.trim(), "columns");
    }
}
