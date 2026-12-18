import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.function.Consumer;

public class CustomCalculator extends JFrame implements ActionListener {
    private static final String WINDOW_TITLE       = "MILES // SPIDER-CALC";
    private static final int WINDOW_WIDTH          = 390;
    private static final int WINDOW_HEIGHT         = 550;
    private static final boolean RESIZABLE         = true;
    private static final int HISTORY_PANEL_WIDTH   = 230;
    private static final int OUTER_PADDING         = 16;
    private static final int BUTTON_GAP            = 10;
    private static final Color BG_MAIN             = new Color(0x0B0B10);
    private static final Color BG_DISPLAY          = new Color(0x14141D);
    private static final Color BG_HISTORY          = new Color(0x14141D);
    private static final Color ACCENT_BORDER       = new Color(0xE62429);
    private static final Color TEXT_PRIMARY        = new Color(0xF5F5FA);
    private static final Color TEXT_SECONDARY      = new Color(0x9A9AB0);
    private static final Color BTN_NUM_BG          = new Color(0x1C1C26);
    private static final Color BTN_NUM_HOVER       = new Color(0x2A2A38);
    private static final Color BTN_NUM_PRESS       = new Color(0x3A1A22);
    private static final Color BTN_FUNC_BG         = new Color(0x252532);
    private static final Color BTN_FUNC_HOVER      = new Color(0x343446);
    private static final Color BTN_FUNC_PRESS      = new Color(0xE62429);
    private static final Color BTN_OP_BG           = new Color(0xE62429);
    private static final Color BTN_OP_HOVER        = new Color(0xFF3B42);
    private static final Color BTN_OP_PRESS        = new Color(0xB8181D);
    private static final Color BTN_OP_TEXT         = new Color(0xFFFFFF);
    private static final Color BTN_EQ_BG           = new Color(0x00D4FF);
    private static final Color BTN_EQ_HOVER        = new Color(0x5CE6FF);
    private static final Color BTN_EQ_PRESS        = new Color(0x0099CC);
    private static final Color BTN_EQ_TEXT         = new Color(0x0B0B10);
    private static final String FONT_FAMILY        = "SansSerif";
    private static final Font FONT_DISPLAY         = new Font(FONT_FAMILY, Font.BOLD, 38);
    private static final Font FONT_EXPRESSION      = new Font(FONT_FAMILY, Font.BOLD, 14);
    private static final Font FONT_BUTTON          = new Font(FONT_FAMILY, Font.BOLD, 20);
    private static final Font FONT_HISTORY_HDR     = new Font(FONT_FAMILY, Font.BOLD, 15);
    private static final Font FONT_HISTORY_ITEM    = new Font(FONT_FAMILY, Font.PLAIN, 14);
    private static final int BUTTON_CORNER_RADIUS  = 12;
    private static final float PRESS_SCALE         = 0.90f;
    private static final int ANIMATION_DELAY_MS    = 16;
    private static final float ANIMATION_SPEED     = 0.35f;
    private static final String[] BUTTON_LABELS = {
        "C",   "DEL", "%",  "÷",
        "7",   "8",   "9",  "×",
        "4",   "5",   "6",  "-",
        "1",   "2",   "3",  "+",
        "+/-", "0",   ".",  "="
    };
    private JLabel expressionLabel;
    private JTextField displayField;
    private HistoryPanel historyPanel;
    private AnimatedButton logToggleButton;
    private SpiderOverlayPane spiderOverlay;
    private boolean isHistoryOpen = false;
    private double firstOperand = 0;
    private String pendingOperator = "";
    private boolean startNewNumber = true;
    private boolean hasError = false;
    public CustomCalculator() {
        setTitle(WINDOW_TITLE);
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setMinimumSize(new Dimension(340, 460));
        setResizable(RESIZABLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        JPanel rootPanel = new JPanel(new BorderLayout(OUTER_PADDING, OUTER_PADDING));
        rootPanel.setBackground(BG_MAIN);
        rootPanel.setBorder(new EmptyBorder(OUTER_PADDING, OUTER_PADDING, OUTER_PADDING, OUTER_PADDING));
        JPanel calculatorBody = new JPanel(new BorderLayout(0, OUTER_PADDING));
        calculatorBody.setBackground(BG_MAIN);
        calculatorBody.add(createDisplayPanel(), BorderLayout.NORTH);
        calculatorBody.add(createButtonGrid(), BorderLayout.CENTER);
        rootPanel.add(calculatorBody, BorderLayout.CENTER);
        historyPanel = new HistoryPanel(this::loadResultFromHistory);
        historyPanel.setVisible(false);
        rootPanel.add(historyPanel, BorderLayout.EAST);
        setContentPane(rootPanel);
        spiderOverlay = new SpiderOverlayPane();
        setGlassPane(spiderOverlay);
        spiderOverlay.setVisible(true);
        setVisible(true);
    }
    private JPanel createDisplayPanel() {
        JPanel displayPanel = new JPanel(new BorderLayout(0, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_DISPLAY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(),
                        BUTTON_CORNER_RADIUS, BUTTON_CORNER_RADIUS));
                g2.setColor(ACCENT_BORDER);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2,
                        BUTTON_CORNER_RADIUS, BUTTON_CORNER_RADIUS));
                g2.dispose();
            }
        };
        displayPanel.setOpaque(false);
        displayPanel.setBorder(new EmptyBorder(12, 14, 14, 16));
        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        logToggleButton = new AnimatedButton("LOG", BTN_FUNC_BG, BTN_OP_BG, BTN_OP_PRESS, TEXT_PRIMARY);
        logToggleButton.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        logToggleButton.setPreferredSize(new Dimension(64, 26));
        logToggleButton.addActionListener(e -> {
            if (spiderOverlay != null) {
                spiderOverlay.shootWebAt(logToggleButton);
            }
            toggleHistoryPanel();
        });
        expressionLabel = new JLabel(" ");
        expressionLabel.setFont(FONT_EXPRESSION);
        expressionLabel.setForeground(TEXT_SECONDARY);
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        topRow.add(logToggleButton, BorderLayout.WEST);
        topRow.add(expressionLabel, BorderLayout.CENTER);
        displayField = new JTextField("0");
        displayField.setFont(FONT_DISPLAY);
        displayField.setForeground(TEXT_PRIMARY);
        displayField.setBackground(BG_DISPLAY);
        displayField.setOpaque(false);
        displayField.setBorder(null);
        displayField.setEditable(false);
        displayField.setHorizontalAlignment(JTextField.RIGHT);
        displayPanel.add(topRow, BorderLayout.NORTH);
        displayPanel.add(displayField, BorderLayout.CENTER);
        return displayPanel;
    }
    private void toggleHistoryPanel() {
        isHistoryOpen = !isHistoryOpen;
        historyPanel.setVisible(isHistoryOpen);
        logToggleButton.setText(isHistoryOpen ? "LOG ×" : "LOG");
        int delta = HISTORY_PANEL_WIDTH + OUTER_PADDING;
        setSize(getWidth() + (isHistoryOpen ? delta : -delta), getHeight());
        revalidate();
        repaint();
    }
    private JPanel createButtonGrid() {
        JPanel gridPanel = new JPanel(new GridLayout(5, 4, BUTTON_GAP, BUTTON_GAP));
        gridPanel.setBackground(BG_MAIN);
        for (String label : BUTTON_LABELS) {
            AnimatedButton btn = createStyledButton(label);
            btn.addActionListener(this);
            gridPanel.add(btn);
        }
        return gridPanel;
    }
    private AnimatedButton createStyledButton(String label) {
        if (label.equals("=")) {
            return new AnimatedButton(label, BTN_EQ_BG, BTN_EQ_HOVER, BTN_EQ_PRESS, BTN_EQ_TEXT);
        } else if (label.equals("÷") || label.equals("×") || label.equals("-") || label.equals("+")) {
            return new AnimatedButton(label, BTN_OP_BG, BTN_OP_HOVER, BTN_OP_PRESS, BTN_OP_TEXT);
        } else if (label.equals("C") || label.equals("DEL") || label.equals("%") || label.equals("+/-")) {
            return new AnimatedButton(label, BTN_FUNC_BG, BTN_FUNC_HOVER, BTN_FUNC_PRESS, TEXT_PRIMARY);
        } else {
            return new AnimatedButton(label, BTN_NUM_BG, BTN_NUM_HOVER, BTN_NUM_PRESS, TEXT_PRIMARY);
        }
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() instanceof Component && spiderOverlay != null) {
            spiderOverlay.shootWebAt((Component) e.getSource());
        }
        String cmd = e.getActionCommand();
        switch (cmd) {
            case "C":
                clearAll();
                break;
            case "DEL":
                handleBackspace();
                break;
            case "+/-":
                handleSignToggle();
                break;
            case "%":
                handlePercent();
                break;
            case ".":
                handleDecimal();
                break;
            case "+":
            case "-":
            case "×":
            case "÷":
                handleOperator(cmd);
                break;
            case "=":
                handleEquals();
                break;
            default:
                handleDigit(cmd);
                break;
        }
    }
    private void handleDigit(String digit) {
        if (hasError) {
            clearAll();
        }
        if (startNewNumber) {
            displayField.setText(digit);
            startNewNumber = false;
        } else {
            String current = displayField.getText();
            displayField.setText(current.equals("0") ? digit : current + digit);
        }
    }
    private void handleDecimal() {
        if (hasError) {
            clearAll();
        }
        if (startNewNumber) {
            displayField.setText("0.");
            startNewNumber = false;
        } else if (!displayField.getText().contains(".")) {
            displayField.setText(displayField.getText() + ".");
        }
    }
    private void handleOperator(String op) {
        if (hasError) {
            return;
        }
        if (!pendingOperator.isEmpty() && !startNewNumber) {
            if (!evaluatePendingOperation()) {
                return;
            }
        } else {
            firstOperand = Double.parseDouble(displayField.getText());
        }
        pendingOperator = op;
        expressionLabel.setText(formatNumber(firstOperand) + " " + pendingOperator);
        startNewNumber = true;
    }
    private void handleEquals() {
        if (hasError || pendingOperator.isEmpty()) {
            return;
        }
        evaluatePendingOperation();
        pendingOperator = "";
        startNewNumber = true;
    }
    private boolean evaluatePendingOperation() {
        double secondOperand = Double.parseDouble(displayField.getText());
        double result;
        switch (pendingOperator) {
            case "+":
                result = firstOperand + secondOperand;
                break;
            case "-":
                result = firstOperand - secondOperand;
                break;
            case "×":
                result = firstOperand * secondOperand;
                break;
            case "÷":
                if (secondOperand == 0) {
                    displayField.setText("Error");
                    expressionLabel.setText("Cannot divide by zero");
                    hasError = true;
                    pendingOperator = "";
                    return false;
                }
                result = firstOperand / secondOperand;
                break;
            default:
                return false;
        }
        String formattedFirst = formatNumber(firstOperand);
        String formattedSecond = formatNumber(secondOperand);
        String formattedResult = formatNumber(result);
        expressionLabel.setText(formattedFirst + " " + pendingOperator + " " + formattedSecond + " =");
        displayField.setText(formattedResult);
        if (historyPanel != null) {
            historyPanel.addEntry(formattedFirst + " " + pendingOperator + " " + formattedSecond + " = " + formattedResult);
        }
        firstOperand = result;
        return true;
    }
    private void handleBackspace() {
        if (hasError) {
            clearAll();
            return;
        }
        if (startNewNumber) {
            return;
        }
        String text = displayField.getText();
        if (text.length() <= 1 || (text.length() == 2 && text.startsWith("-"))) {
            displayField.setText("0");
            startNewNumber = true;
        } else {
            displayField.setText(text.substring(0, text.length() - 1));
        }
    }
    private void handleSignToggle() {
        if (hasError) {
            return;
        }
        double value = Double.parseDouble(displayField.getText());
        if (value != 0) {
            displayField.setText(formatNumber(-value));
        }
    }
    private void handlePercent() {
        if (hasError) {
            return;
        }
        double value = Double.parseDouble(displayField.getText());
        displayField.setText(formatNumber(value / 100.0));
        startNewNumber = true;
    }
    private void clearAll() {
        firstOperand = 0;
        pendingOperator = "";
        startNewNumber = true;
        hasError = false;
        displayField.setText("0");
        expressionLabel.setText(" ");
    }
    private void loadResultFromHistory(String value) {
        if (hasError) {
            clearAll();
        }
        displayField.setText(value);
        startNewNumber = false;
    }
    private String formatNumber(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "Error";
        }
        if (value == 0) {
            value = 0;
        }
        if (Math.abs(value) < 1e15 && value == Math.rint(value)) {
            return String.format("%d", (long) value);
        }
        DecimalFormat df = new DecimalFormat("0.########", DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(value);
    }
    private static class AnimatedButton extends JButton {
        private final Color baseColor;
        private final Color hoverColor;
        private final Color pressColor;
        private boolean isHovered = false;
        private boolean isPressed = false;
        private float currentScale = 1.0f;
        private float targetScale = 1.0f;
        private final Timer animTimer;
        public AnimatedButton(String text, Color baseColor, Color hoverColor, Color pressColor, Color textColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.pressColor = pressColor;
            setFont(FONT_BUTTON);
            setForeground(textColor);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            animTimer = new Timer(ANIMATION_DELAY_MS, e -> {
                currentScale += (targetScale - currentScale) * ANIMATION_SPEED;
                if (Math.abs(targetScale - currentScale) < 0.005f) {
                    currentScale = targetScale;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    isPressed = false;
                    targetScale = 1.0f;
                    animTimer.start();
                    repaint();
                }
                @Override
                public void mousePressed(MouseEvent e) {
                    isPressed = true;
                    targetScale = PRESS_SCALE;
                    animTimer.start();
                    repaint();
                }
                @Override
                public void mouseReleased(MouseEvent e) {
                    isPressed = false;
                    targetScale = 1.0f;
                    animTimer.start();
                    repaint();
                }
            });
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            double offsetX = (w - w * currentScale) / 2.0;
            double offsetY = (h - h * currentScale) / 2.0;
            g2.translate(offsetX, offsetY);
            g2.scale(currentScale, currentScale);
            Color fill = isPressed ? pressColor : (isHovered ? hoverColor : baseColor);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, BUTTON_CORNER_RADIUS, BUTTON_CORNER_RADIUS));
            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            String text = getText();
            int textX = (w - fm.stringWidth(text)) / 2;
            int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, textX, textY);
            g2.dispose();
        }
    }
    private static class HistoryPanel extends JPanel {
        private final DefaultListModel<String> listModel;
        private final JList<String> historyList;
        public HistoryPanel(Consumer<String> onResultSelected) {
            setLayout(new BorderLayout(0, 10));
            setOpaque(false);
            setPreferredSize(new Dimension(HISTORY_PANEL_WIDTH, 0));
            setBorder(new EmptyBorder(12, 12, 12, 12));
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setOpaque(false);
            JLabel titleLabel = new JLabel("CALC LOG");
            titleLabel.setFont(FONT_HISTORY_HDR);
            titleLabel.setForeground(TEXT_PRIMARY);
            AnimatedButton clearBtn = new AnimatedButton("Clear", BTN_FUNC_BG, BTN_OP_BG, BTN_OP_PRESS, TEXT_PRIMARY);
            clearBtn.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
            clearBtn.setPreferredSize(new Dimension(64, 28));
            headerPanel.add(titleLabel, BorderLayout.WEST);
            headerPanel.add(clearBtn, BorderLayout.EAST);
            listModel = new DefaultListModel<>();
            historyList = new JList<>(listModel);
            historyList.setBackground(BG_HISTORY);
            historyList.setForeground(TEXT_SECONDARY);
            historyList.setSelectionBackground(BTN_NUM_HOVER);
            historyList.setSelectionForeground(TEXT_PRIMARY);
            historyList.setFont(FONT_HISTORY_ITEM);
            historyList.setFixedCellHeight(30);
            historyList.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    String selected = historyList.getSelectedValue();
                    if (selected != null && selected.contains("=")) {
                        String resultPart = selected.substring(selected.lastIndexOf("=") + 1).trim();
                        onResultSelected.accept(resultPart);
                        historyList.clearSelection();
                    }
                }
            });
            clearBtn.addActionListener(e -> listModel.clear());
            JScrollPane scrollPane = new JScrollPane(historyList);
            scrollPane.setBorder(null);
            scrollPane.getViewport().setBackground(BG_HISTORY);
            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
        }
        public void addEntry(String entry) {
            listModel.add(0, entry);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_HISTORY);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(),
                    BUTTON_CORNER_RADIUS, BUTTON_CORNER_RADIUS));
            g2.setColor(ACCENT_BORDER);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2,
                    BUTTON_CORNER_RADIUS, BUTTON_CORNER_RADIUS));
            g2.dispose();
            super.paintComponent(g);
        }
    }
    private static class SpiderOverlayPane extends JComponent {
        private static final int SPIDEY_DROP_DEPTH      = 88;
        private static final float SPIDER_ANIM_SPEED    = 0.025f;
        private static final Color SUIT_BLACK           = new Color(0x111118);
        private static final Color SUIT_RED             = new Color(0xE62429);
        private static final Color EYE_WHITE            = new Color(0xFFFFFF);
        private static final Color WEB_COLOR            = new Color(0xF0F4FF);
        private float progress = 1.0f;
        private boolean active = false;
        private int targetX, targetY;
        private int spideyX, maxDropY;
        private final Timer animTimer;
        public SpiderOverlayPane() {
            setOpaque(false);
            animTimer = new Timer(16, e -> {
                progress += SPIDER_ANIM_SPEED;
                if (progress >= 1.0f) {
                    progress = 1.0f;
                    active = false;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
        }
        @Override
        public boolean contains(int x, int y) {
            return false;
        }
        public void shootWebAt(Component target) {
            Point center = SwingUtilities.convertPoint(
                    target, target.getWidth() / 2, target.getHeight() / 2, this);
            targetX = center.x;
            targetY = center.y;
            int offsetX = (targetY < 110) ? 85 : 0;
            spideyX = Math.max(45, Math.min(getWidth() - 45, targetX + offsetX));
            maxDropY = (targetY < 110) ? 55 : Math.max(45, Math.min(SPIDEY_DROP_DEPTH, targetY - 60));
            progress = 0.0f;
            active = true;
            animTimer.restart();
            repaint();
        }
        @Override
        protected void paintComponent(Graphics g) {
            if (!active) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float currentY;
            float webExtend = 0f;
            float webAlpha = 1f;
            float impactProgress = 0f;
            if (progress < 0.30f) {
                float t = progress / 0.30f;
                float easeOut = 1f - (1f - t) * (1f - t);
                currentY = -45f + (maxDropY + 45f) * easeOut;
            } else if (progress < 0.50f) {
                currentY = maxDropY;
                webExtend = (progress - 0.30f) / 0.20f;
            } else if (progress < 0.72f) {
                currentY = maxDropY;
                webExtend = 1f;
                impactProgress = (progress - 0.50f) / 0.22f;
            } else {
                float t = (progress - 0.72f) / 0.28f;
                float easeIn = t * t;
                currentY = maxDropY - (maxDropY + 45f) * easeIn;
                webExtend = 1f;
                webAlpha = Math.max(0f, 1f - t * 1.4f);
                impactProgress = 1f;
            }
            g2.setColor(WEB_COLOR);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Line2D.Float(spideyX, 0, spideyX, Math.max(0, currentY - 22)));
            if (webExtend > 0f && webAlpha > 0.01f) {
                float wristX = spideyX + (targetX >= spideyX ? 12f : -12f);
                float wristY = currentY + 14f;
                float tipX = wristX + (targetX - wristX) * webExtend;
                float tipY = wristY + (targetY - wristY) * webExtend;
                Composite oldComp = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, webAlpha));
                g2.setColor(WEB_COLOR);
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Float(wristX, wristY, tipX, tipY));
                if (impactProgress > 0f) {
                    drawWebSplat(g2, targetX, targetY, 10f + 16f * Math.min(1f, impactProgress * 1.5f));
                }
                g2.setComposite(oldComp);
            }
            drawMilesMorales(g2, spideyX, currentY, targetX >= spideyX, webExtend > 0f && progress < 0.72f);
            g2.dispose();
        }
        private void drawMilesMorales(Graphics2D g2, float x, float y, boolean aimRight, boolean shooting) {
            g2.setColor(SUIT_BLACK);
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Float(x - 5, y - 16, x - 11, y - 26));
            g2.draw(new Line2D.Float(x - 11, y - 26, x - 2, y - 34));
            g2.draw(new Line2D.Float(x + 5, y - 16, x + 11, y - 26));
            g2.draw(new Line2D.Float(x + 11, y - 26, x + 2, y - 34));
            Path2D torso = new Path2D.Float();
            torso.moveTo(x - 11, y - 4);
            torso.lineTo(x + 11, y - 4);
            torso.lineTo(x + 6, y - 20);
            torso.lineTo(x - 6, y - 20);
            torso.closePath();
            g2.setColor(SUIT_BLACK);
            g2.fill(torso);
            g2.setColor(SUIT_RED);
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(new Line2D.Float(x - 10, y - 5, x, y - 12));
            g2.draw(new Line2D.Float(x + 10, y - 5, x, y - 12));
            g2.fill(new Ellipse2D.Float(x - 2.5f, y - 15f, 5f, 5f));
            int dir = aimRight ? 1 : -1;
            g2.setColor(SUIT_BLACK);
            g2.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Float(x - dir * 10, y - 4, x - dir * 17, y + 4));
            float handX = x + dir * (shooting ? 13 : 16);
            float handY = y + (shooting ? 14 : 6);
            g2.draw(new Line2D.Float(x + dir * 10, y - 4, handX, handY));
            g2.setColor(SUIT_RED);
            g2.fill(new Ellipse2D.Float(handX - 2.5f, handY - 2.5f, 5f, 5f));
            g2.setColor(SUIT_BLACK);
            g2.fill(new Ellipse2D.Float(x - 10, y - 5, 20, 23));
            g2.setColor(SUIT_RED);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new Ellipse2D.Float(x - 10, y - 5, 20, 23));
            drawSpiderEye(g2, x - 4.5f, y + 7f, -1);
            drawSpiderEye(g2, x + 4.5f, y + 7f, 1);
        }
        private void drawSpiderEye(Graphics2D g2, float cx, float cy, int side) {
            Path2D eye = new Path2D.Float();
            eye.moveTo(cx - side * 1.5f, cy + 1f);
            eye.lineTo(cx + side * 4.5f, cy - 2.5f);
            eye.lineTo(cx + side * 3.5f, cy + 3.5f);
            eye.closePath();
            g2.setColor(EYE_WHITE);
            g2.fill(eye);
            g2.setColor(SUIT_RED);
            g2.setStroke(new BasicStroke(1.3f));
            g2.draw(eye);
        }
        private void drawWebSplat(Graphics2D g2, int cx, int cy, float radius) {
            g2.setColor(WEB_COLOR);
            g2.setStroke(new BasicStroke(1.6f));
            int spokes = 8;
            for (int i = 0; i < spokes; i++) {
                double angle = (2 * Math.PI * i) / spokes;
                g2.draw(new Line2D.Float(
                        cx, cy,
                        (float) (cx + Math.cos(angle) * radius),
                        (float) (cy + Math.sin(angle) * radius)));
            }
            g2.draw(new Ellipse2D.Float(cx - radius * 0.45f, cy - radius * 0.45f, radius * 0.9f, radius * 0.9f));
            g2.draw(new Ellipse2D.Float(cx - radius * 0.85f, cy - radius * 0.85f, radius * 1.7f, radius * 1.7f));
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(CustomCalculator::new);
    }
}