package org.delcom.usernamespringbootcashflow.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Konfigurasi global loading indicator Vaadin (delay responsif). */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent -> {
            var config = uiEvent.getUI().getLoadingIndicatorConfiguration();
            config.setFirstDelay(150);
            config.setSecondDelay(600);
            config.setThirdDelay(1500);
            // <vaadin-connection-indicator> berada di luar landmark manapun -> Axe 'region'
            uiEvent.getUI().getPage().executeJs(
                    "const mark = () => document.querySelectorAll('vaadin-connection-indicator').forEach(el => {"
                            + " el.setAttribute('role', 'region'); el.setAttribute('aria-label', 'Status koneksi'); });"
                            + " mark(); setTimeout(mark, 500); setTimeout(mark, 2000);");
        });
    }
}