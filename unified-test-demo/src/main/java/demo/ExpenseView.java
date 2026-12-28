package demo;

import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Section;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.streams.UploadHandler;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** An expense form with the fields, menus, tabs, details, accordion and upload a typical Flow app has. */
@AnonymousAllowed
@Route("expense")
public class ExpenseView extends VerticalLayout {

    public ExpenseView() {
        TextArea notes = new TextArea("Notes");
        IntegerField nights = new IntegerField("Nights");
        BigDecimalField amount = new BigDecimalField("Amount");
        DateTimePicker departure = new DateTimePicker("Departure");
        departure.setI18n(new DateTimePicker.DateTimePickerI18n()
                .setBadInputErrorMessage("Enter a valid date and time")
                .setIncompleteInputErrorMessage("Enter both a date and a time"));
        DatePicker returnDate = new DatePicker("Return date");
        // a field in its own locale: Finnish dates read 1.7.2026
        DateTimePicker arrival = new DateTimePicker("Arrival");
        arrival.setLocale(Locale.forLanguageTag("fi-FI"));
        arrival.setI18n(new DateTimePicker.DateTimePickerI18n()
                .setIncompleteInputErrorMessage("Enter both a date and a time"));

        Span status = new Span();
        status.setId("status");

        Tabs filter = new Tabs(new Tab("Open"), new Tab("Approved"), new Tab("Rejected"));
        filter.addSelectedChangeListener(e -> status.setText("Showing " + e.getSelectedTab().getLabel()));

        TextField costCenter = new TextField("Cost center");
        Details advanced = new Details("Advanced", costCenter);

        // an accordion's panels, which a user sees as an accordion, not as details (#838); the first one is open
        Accordion trip = new Accordion();
        trip.add("Travel", new TextField("Destination"));
        AccordionPanel lodging = trip.add("Lodging", new TextField("Hotel"));
        Button addHotel = new Button("Add a hotel", e -> lodging.setOpened(true));
        Button hideTrip = new Button("Hide the trip", e -> trip.close());
        trip.addOpenedChangeListener(e -> status.setText("Open panel: "
                + e.getOpenedPanel().map(AccordionPanel::getSummaryText).orElse("none")));

        MenuBar menu = new MenuBar();
        MenuItem file = menu.addItem("File");
        MenuItem export = file.getSubMenu().addItem("Export");
        export.getSubMenu().addItem("PDF", e -> status.setText("Exported PDF"));
        export.getSubMenu().addItem("CSV", e -> status.setText("Exported CSV"));
        file.getSubMenu().addItem("Print", e -> status.setText("Printed"));
        menu.addItem("Help", e -> status.setText("Help opened"));

        Upload receipt = new Upload(UploadHandler.inMemory((metadata, bytes) -> status.setText(
                "Received " + metadata.fileName() + ": " + new String(bytes, StandardCharsets.UTF_8))));
        receipt.setId("receipt");

        // a single-shot "attach a file" upload: the list is cleared once the file has been handled
        Span attachments = new Span();
        attachments.setId("attachments");
        Upload attachment = new Upload();
        attachment.setId("attachment");
        attachment.setUploadHandler(UploadHandler.inMemory((metadata, bytes) -> {
            attachments.setText((attachments.getText().isEmpty() ? "" : attachments.getText() + ", ")
                    + metadata.fileName());
            attachment.clearFileList();
        }));

        Div summary = new Div(new Span("Total"), new Span("120.50"));
        summary.addClassName("summary");
        Section help = new Section(new Span("Expenses are paid monthly."));

        Button save = new Button("Save", e -> Notification.show("Saved: " + notes.getValue() + " / "
                + nights.getValue() + " nights / " + amount.getValue() + " / " + departure.getValue() + " / "
                + returnDate.getValue() + " / " + costCenter.getValue()));
        add(menu, filter, status, notes, nights, amount, departure, arrival, returnDate, advanced, trip, addHotel, hideTrip, receipt,
                attachment, attachments, summary, help, save);
    }
}
