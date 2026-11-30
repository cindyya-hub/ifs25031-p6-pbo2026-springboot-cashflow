package org.delcom.usernamespringbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;

/** Kartu konten halaman. */
public class PageCard extends Div {

    public PageCard(Component... children) {
        addClassName("page-card");
        add(children);
    }
}
