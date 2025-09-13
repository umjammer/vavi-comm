package examples.BlackBox;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;


class OneWayMouseListener implements MouseListener {

    final CtlSigDisplay owner;

    public OneWayMouseListener(CtlSigDisplay owner) {
        this.owner = owner;
    }

    @Override
    public void mouseClicked(MouseEvent event) {
    }

    @Override
    public void mouseEntered(MouseEvent event) {
    }

    @Override
    public void mouseExited(MouseEvent event) {
    }

    @Override
    public void mousePressed(MouseEvent event) {
        ToggleLabel component = (ToggleLabel) event.getComponent();
        component.setState(false);
    }

    @Override
    public void mouseReleased(MouseEvent event) {
    }
}
