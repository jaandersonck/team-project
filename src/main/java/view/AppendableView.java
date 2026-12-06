package view;

import java.awt.Component;

/** A view that accepts panels before or after its main content. */
public interface AppendableView {
    default void appendView(Component panel) {
        appendView(panel, false);
    }

    /** Pass true to insert the panel first, or false to append it last. */
    void appendView(Component panel, boolean first);
}
