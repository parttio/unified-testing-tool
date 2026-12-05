---
section: Fixed
---
- **Vaadin 8 Testing Tool: a date set as a user types it** ([#970](https://github.com/parttio/unified-testing-tool/issues/970)):
  `setValue(LocalDate)` and `setValue(LocalDateTime)` on a date field type the date in the field's own format, read
  from its widget, and leave the field, so that the field's range and parse checks run as for a user. A date out of
  the field's range now shows "Date is out of allowed range" and keeps its text. Before, the client's ISO setter
  emptied the field, and the next round trip turned the error into the Binder's "required" message. The ISO setter
  remains for a field whose format can't be read.
