package orangehrm.function.pim;

import api.core.JsonBody;
import io.qameta.allure.Feature;
import orangehrm.function.Catalogue;
import orangehrm.function.CatalogueTest;

import java.util.List;

@Feature("PIM: configuration")
public class PimCataloguesTest extends CatalogueTest {
    @Override
    protected List<Catalogue> catalogues() {
        return List.of(
                Catalogue.of("termination reasons", "pim/viewTerminationReasons", "Name", "Name", 100, pim().terminationReasons()),
                Catalogue.of("reporting methods", "pim/viewReportingMethods", "Name", "Name", 100, pim().reportingMethods()),
                Catalogue.of("custom fields", "pim/listCustomFields", "Field Name", "Custom Field Name", 250, pim().customFields())
                        .body(name -> JsonBody.of("fieldName", name, "fieldType", 0, "screen", "personal", "extraData", null))
                        .alsoRequires(page -> {
                            page.select("Screen", "Contact Details");
                            page.select("Type", "Text or Number");
                        }, "Screen", "Type"));
    }
}
