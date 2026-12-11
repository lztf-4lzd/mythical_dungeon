package source.presentation.gui.ui;

import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;

public final class HtmlLabels {

    private HtmlLabels() {}

    private static int calculateHtmlHeight(JLabel label, int availableWidth) {
        if (label == null || availableWidth <= 0) {
            return (label != null && label.getPreferredSize() != null) ? label.getPreferredSize().height : 0;
        }
        String text = label.getText();
        if (text == null || !text.regionMatches(true, 0, "<html>", 0, 6)) {
            return (label.getPreferredSize() != null) ? label.getPreferredSize().height : 0;
        }
        View view = (View) label.getClientProperty(BasicHTML.propertyKey);
        if (view == null) {
            view = BasicHTML.createHTMLView(label, text);
        }
        if (view == null) {
            return (label.getPreferredSize() != null) ? label.getPreferredSize().height : 0;
        }
        Insets insets = label.getInsets();
        int horizInsets = (insets != null) ? (insets.left + insets.right) : 0;
        int vertInsets = (insets != null) ? (insets.top + insets.bottom) : 0;
        int contentWidth = Math.max(1, availableWidth - horizInsets);
        view.setSize(contentWidth, 0.0f);
        int contentHeight = (int) Math.ceil(view.getPreferredSpan(View.Y_AXIS));
        return contentHeight + vertInsets;
    }

    public static int autoFitHtml(JLabel label, int availableWidth) {
        if (label == null || availableWidth <= 0) {
            return 0;
        }
        int neededHeight = calculateHtmlHeight(label, availableWidth);
        int currentHeight = (label.getPreferredSize() != null) ? label.getPreferredSize().height : 0;
        int targetHeight = Math.max(currentHeight, neededHeight);
        Dimension dim = new Dimension(availableWidth, targetHeight);
        label.setPreferredSize(dim);
        label.setMinimumSize(dim);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, targetHeight));
        return targetHeight;
    }
}
