package com.vaadin.testing.unified.archunit.fixtures;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.Route;

/** One of the application's Flow views, which a test in the Parity Check can't name. */
@Route("profile")
public class ParityViewFixture extends Div implements HasUrlParameter<String> {

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter String parameter) {}
}
