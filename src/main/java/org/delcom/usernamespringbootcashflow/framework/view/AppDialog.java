package org.delcom.usernamespringbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/** Dialog standar: header primer (#2563EB, teks putih), footer abu-abu (#F3F4F6) dengan tombol di kanan. */
public class AppDialog extends Dialog {

    private final HorizontalLayout footer = new HorizontalLayout();

    public AppDialog(String title) {
        addClassName("app-dialog");
        setModal(true);
        setCloseOnOutsideClick(false);

        Div header = new Div(new Span(title));
        header.addClassName("app-dialog-header");
        header.getStyle().set("background", "#2563EB").set("color", "#FFFFFF")
                .set("padding", "12px 20px").set("font-weight", "600").set("width", "100%")
                .set("box-sizing", "border-box");
        getHeader().add(header);

        footer.addClassName("app-dialog-footer");
        footer.setWidthFull();
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        footer.getStyle().set("background", "#F3F4F6").set("border-top", "1px solid #D1D5DB")
                .set("padding", "10px 20px").set("box-sizing", "border-box");
        getFooter().add(footer);
    }

    public void addAction(Component... actions) {
        footer.add(actions);
    }
}
