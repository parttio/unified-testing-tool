package petclinic;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.util.concurrent.ThreadLocalRandom;

/**
 * User Tasks shared by the spike's tests. The whole run shares one PetClinic and its in-memory database, so a test
 * that changes data works on an owner of its own, with a last name no other test searches for.
 */
final class PetClinicTasks {

    private PetClinicTasks() {
    }

    /** A last name no seeded owner starts with, and no other test uses: "Spike" and five random letters. */
    static String uniqueLastName() {
        StringBuilder name = new StringBuilder("Spike");
        for (int i = 0; i < 5; i++) {
            name.append((char) ('a' + ThreadLocalRandom.current().nextInt(26)));
        }
        return name.toString();
    }

    /** Adds an owner through the owner form; ends on the new owner's details. */
    static void addOwner(UnifiedPage page, String firstName, String lastName) {
        page.step("Add the owner " + firstName + " " + lastName, () -> {
            page.navigate("owners");
            page.find(UnifiedButton.class).withText("Add Owner").click();
            fillOwner(page, firstName, lastName, "12 Spike Road", "Turku", "0401234567");
            page.find(UnifiedButton.class).withText("Add Owner").click();
        });
    }

    static void fillOwner(UnifiedPage page, String firstName, String lastName, String address, String city,
            String telephone) {
        page.find(UnifiedTextField.class).withLabel("First Name").setValue(firstName);
        page.find(UnifiedTextField.class).withLabel("Last Name").setValue(lastName);
        page.find(UnifiedTextField.class).withLabel("Address").setValue(address);
        page.find(UnifiedTextField.class).withLabel("City").setValue(city);
        page.find(UnifiedTextField.class).withLabel("Telephone").setValue(telephone);
    }
}
