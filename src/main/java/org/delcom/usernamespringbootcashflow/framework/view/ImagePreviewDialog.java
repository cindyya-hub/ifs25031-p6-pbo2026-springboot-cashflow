package org.delcom.usernamespringbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Modal preview gambar: klik gambar untuk toggle zoom 1.0x <-> 1.8x, plus tombol Perkecil/Perbesar/Tutup. */
public class ImagePreviewDialog extends AppDialog {

    private final Image image;
    private double zoom = 1.0;

    public ImagePreviewDialog(String src, String title) {
        super(title);
        setWidth("720px");
        image = new Image(src, title);
        image.addClassName("clickable");
        image.addClickListener(e -> setZoom(zoom == 1.0 ? 1.8 : 1.0));
        Div viewport = new Div(image);
        viewport.getStyle().set("overflow", "auto").set("max-height", "65vh").set("text-align", "center");
        add(viewport);

        Button smaller = new Button("Perkecil", e -> setZoom(Math.max(0.4, zoom - 0.2)));
        Button bigger = new Button("Perbesar", e -> setZoom(Math.min(3.0, zoom + 0.2)));
        Button close = new Button("Tutup", e -> close());
        addAction(smaller, bigger, close);
        setZoom(1.0);
    }

    private void setZoom(double value) {
        zoom = value;
        image.getStyle().set("width", Math.round(zoom * 100) + "%").set("max-width", "none");
    }
}
