package view;

import java.awt.Component;

/**
 * Defines a JFrame which can have further panels appended to it 
 * (allows for behaviour diverging from typical add())
 */
public interface AppendableView {
    public void appendView(Component panel);
}
