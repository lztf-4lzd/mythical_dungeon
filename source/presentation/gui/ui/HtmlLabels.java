package source.presentation.gui.ui;

import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;

/**
 * Tiện ích tính chiều cao động cho JLabel chứa HTML và tự động điều chỉnh kích thước
 * nhằm tránh cắt chữ khi văn bản tự động xuống dòng.
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
public final class HtmlLabels {

    /** Ngăn khởi tạo lớp tiện ích tĩnh. */
    private HtmlLabels() {}

    /**
     * Tính chiều cao cần thiết cho JLabel hiển thị HTML ở một chiều rộng khả dụng cho trước.
     *
     * @param label          nhãn chứa văn bản HTML
     * @param availableWidth chiều rộng khả dụng tính bằng pixel
     * @return chiều cao ưu tiên tính bằng pixel
     */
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

    /**
     * Tự động cập nhật preferred/minimum/maximum size của nhãn HTML để tránh cắt chữ trong bố cục hẹp.
     *
     * @param label          nhãn JLabel cần căn chỉnh
     * @param availableWidth chiều rộng khả dụng tính bằng pixel
     * @return chiều cao sau khi điều chỉnh tính bằng pixel
     */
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
