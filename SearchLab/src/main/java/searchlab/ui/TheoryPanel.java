package searchlab.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;

import searchlab.ui.components.GlassCard;
import searchlab.ui.components.OptionList;
import searchlab.ui.components.Widgets;

/** "Teoria & Udhëzuesi": explanations, pseudocode, complexity, guide and references. */
public class TheoryPanel extends JPanel {
    private final JEditorPane content = new JEditorPane();
    private final String[] cache = new String[TheoryContent.SECTIONS.length];

    public TheoryPanel() {
        super(new BorderLayout(16, 0));
        setOpaque(false);
        setBorder(new EmptyBorder(16, 18, 18, 18));

        String[] subs = {"Pyetja kërkimore dhe complexity", "O(log n) · përgjysmim", "O(log log n) · O(n)", "Dy faza · O(log i)",
                "Rregulli i numërimit", "Teoria dhe matjet", "Si përdoret SearchLab", "8 demonstrime", "Literatura"};
        Color[] colors = {Theme.LIGHT, new Color(0x3B82F6), Theme.CYAN, new Color(0xA78BFA), Theme.ORANGE,
                Theme.WARNING, Theme.SUCCESS, Theme.VIOLET, Theme.TEXT2};
        OptionList nav = new OptionList(TheoryContent.SECTIONS, subs, colors);
        GlassCard navCard = new GlassCard(new BorderLayout(0, 6));
        navCard.add(Widgets.section("Përmbajtja"), BorderLayout.NORTH);
        navCard.add(nav, BorderLayout.CENTER);
        JScrollPane navScroll = Widgets.scroll(navCard, false);
        navScroll.setPreferredSize(new Dimension(300, 400));
        add(navScroll, BorderLayout.WEST);

        content.setEditable(false);
        content.setOpaque(false);
        HTMLEditorKit kit = new HTMLEditorKit();
        StyleSheet ss = kit.getStyleSheet();
        ss.addRule("body { font-family: '" + Theme.FAMILY + "'; font-size: 14pt; color: #D5E6F8; margin: 6px 14px 20px 10px; }");
        ss.addRule("h1 { font-size: 23pt; color: #F4F8FF; margin-top: 4px; margin-bottom: 8px; }");
        ss.addRule("h2 { font-size: 16pt; color: #73C7FF; margin-top: 16px; margin-bottom: 6px; }");
        ss.addRule("p { margin-top: 4px; margin-bottom: 8px; }");
        ss.addRule("li { margin-bottom: 5px; }");
        ss.addRule("b { color: #FFFFFF; }");
        ss.addRule("code { font-family: '" + Theme.MONO + "'; color: #00D9FF; }");
        ss.addRule("pre { font-family: '" + Theme.MONO + "'; font-size: 12.5pt; color: #CFE8FF; margin: 0; }");
        ss.addRule("td { font-size: 13pt; color: #D5E6F8; }");
        content.setEditorKit(kit);

        GlassCard reader = new GlassCard(new BorderLayout(), 18, 20, true);
        JScrollPane sp = Widgets.scroll(content, false);
        reader.add(sp, BorderLayout.CENTER);
        add(reader, BorderLayout.CENTER);

        nav.addSelectionListener(this::show);
        show(0);
    }

    private void show(int section) {
        if (cache[section] == null) {
            cache[section] = TheoryContent.html(section);
        }
        content.setText(cache[section]);
        SwingUtilities.invokeLater(() -> content.scrollRectToVisible(new java.awt.Rectangle(0, 0, 1, 1)));
        content.setCaretPosition(0);
    }
}
