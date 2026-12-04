---
section: New
---
- **The Vaadin 8 Testing Tool covers the rest of its subset, and the Name Map**
  ([#949](https://github.com/parttio/unified-testing-tool/issues/949)): a Parity Check now also finds DateField and
  DateTimeField, CheckBox, RadioButtonGroup, ComboBox, MenuBar, Link, Window (as a dialog), TabSheet, Accordion,
  Upload, LoginForm, TextArea and PasswordField, and sorts a Grid and opens its row details. A nameless control with
  neither an image alt nor a tooltip takes its name from the Name Map, `vaadin8-name-map.txt` on the test classpath
  (or `vaadin.testing.vaadin8.name-map`), with lines `Settings = in: actions 2` or `Share = css: .v-button.share`. A
  name missing from it fails, naming the Name Map; the Findable View and Near Misses say where a stand-in name came
  from. What has no Vaadin 8 counterpart (a column's id, removing a sort, closing the open accordion panel, "Forgot
  password", menu overflow) fails with "… is not supported on Vaadin 8". New guide page: [The Parity
  Check](../guide/parity-check.md).
