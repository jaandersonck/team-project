package view;

import java.awt.Component;

/**
 * Defines a view which can have further panels appended to it
 * (allows for behaviour diverging from typical add())
 */
public interface AppendableView {
    public void appendView(Component panel);

    /** Insert first when true, or append last when false. */
    void appendView(Component panel, boolean first);
}
