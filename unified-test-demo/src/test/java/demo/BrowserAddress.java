package demo;

import com.vaadin.browserless.ExecutedJavaScript;
import com.vaadin.browserless.JavaScriptHandler;

// --8<-- [start:handler]
/** Answers the application's question for the browser's address, on Browserless. */
public class BrowserAddress implements JavaScriptHandler {

    @Override
    public void handle(ExecutedJavaScript.Execution call) {
        if (call.isWaitingForResult() && call.getExpression().contains("window.location.href")) {
            call.resolve("http://localhost:8080/share");
        }
    }
}
// --8<-- [end:handler]
