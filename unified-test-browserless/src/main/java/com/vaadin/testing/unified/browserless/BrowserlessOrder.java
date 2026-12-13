package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.dom.Element;
import com.vaadin.flow.dom.Node;
import com.vaadin.flow.dom.ShadowRoot;
import com.vaadin.flow.internal.nodefeature.VirtualChildrenList;
import java.util.ArrayList;
import java.util.List;

/**
 * The page's order on Browserless ({@link com.vaadin.testing.unified.UnifiedElement#isBefore}): the order of the
 * server-side elements, as the browser's would be. A shadow root, the host's own parts, comes before its light
 * children, as in a browser; an overlay attached as a virtual child comes after its parent's children, in the order
 * they were attached.
 */
final class BrowserlessOrder {
    private BrowserlessOrder() {}

    /** Whether {@code a} comes before {@code b}, neither inside the other. */
    static boolean isBefore(Element a, Element b) {
        List<Node<?>> pa = path(a);
        List<Node<?>> pb = path(b);
        int i = 0;
        while (i < pa.size() && i < pb.size() && pa.get(i).equals(pb.get(i))) {
            i++;
        }
        if (i == 0 || i == pa.size() || i == pb.size()) {
            // in different trees, the same, or one inside the other
            return false;
        }
        Node<?> parent = pa.get(i - 1);
        return position(parent, pa.get(i)) < position(parent, pb.get(i));
    }

    /** From the root down to {@code node}: each node's parent, or a shadow root's host. */
    private static List<Node<?>> path(Node<?> node) {
        List<Node<?>> path = new ArrayList<>();
        for (Node<?> n = node; n != null; n = n instanceof ShadowRoot root ? root.getHost() : n.getParentNode()) {
            path.add(0, n);
        }
        return path;
    }

    /** Where {@code child} is among what {@code parent} holds: its shadow root, its children, then its overlays. */
    private static long position(Node<?> parent, Node<?> child) {
        if (child instanceof ShadowRoot) {
            return -1;
        }
        int index = parent.indexOfChild((Element) child);
        if (index >= 0) {
            return index;
        }
        // a virtual child: after every child, in the order it was attached
        return (long) Integer.MAX_VALUE + parent.getNode().getFeature(VirtualChildrenList.class).indexOf(child.getNode());
    }
}
