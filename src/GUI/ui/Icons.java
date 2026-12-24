package GUI.ui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Iconos vectoriales dibujados con Java2D (estilo lineal, cuadricula de 24x24).
 * No requieren archivos externos y se ven nitidos a cualquier tamano.
 */
public final class Icons {

    public enum Type {
        ALERT, BOOK, HEART, BOX, USERS, CLIPBOARD, CHART, LOGOUT, BACK, POWER, REFRESH, PLUS,
        SEARCH, MAIL, LOCK, USER, PHONE, CHECK, ARROW_RIGHT, SHIELD, MAP_PIN, CLOCK, INFO, X
    }

    private Icons() {
    }

    public static Icon of(Type type, int size, Color color) {
        return new VectorIcon(type, size, color);
    }

    private static final class VectorIcon implements Icon {
        private final Type type;
        private final int size;
        private final Color color;

        VectorIcon(Type type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            double s = size / 24.0;
            g2.scale(s, s);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            paint(g2, type);
            g2.dispose();
        }
    }

    private static void paint(Graphics2D g, Type type) {
        switch (type) {
            case ALERT: {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 3);
                p.lineTo(22, 20);
                p.lineTo(2, 20);
                p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(12, 9, 12, 13.5));
                g.fill(new Ellipse2D.Double(10.9, 15.9, 2.2, 2.2));
                break;
            }
            case BOOK: {
                g.draw(new RoundRectangle2D.Double(4, 3, 16, 18, 3, 3));
                g.draw(new Line2D.Double(8, 3, 8, 21));
                g.draw(new Line2D.Double(11, 8, 16, 8));
                g.draw(new Line2D.Double(11, 12, 16, 12));
                break;
            }
            case HEART: {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 20);
                p.curveTo(4, 14.5, 2, 11, 3.3, 7.4);
                p.curveTo(4.8, 3.6, 10, 3.2, 12, 7);
                p.curveTo(14, 3.2, 19.2, 3.6, 20.7, 7.4);
                p.curveTo(22, 11, 20, 14.5, 12, 20);
                p.closePath();
                g.draw(p);
                break;
            }
            case BOX: {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 2.5);
                p.lineTo(20.5, 7);
                p.lineTo(20.5, 17);
                p.lineTo(12, 21.5);
                p.lineTo(3.5, 17);
                p.lineTo(3.5, 7);
                p.closePath();
                g.draw(p);
                Path2D q = new Path2D.Double();
                q.moveTo(3.5, 7);
                q.lineTo(12, 11.5);
                q.lineTo(20.5, 7);
                g.draw(q);
                g.draw(new Line2D.Double(12, 11.5, 12, 21.5));
                break;
            }
            case USERS: {
                g.draw(new Ellipse2D.Double(5, 4, 7, 7));
                g.draw(new Arc2D.Double(2, 13, 13, 12, 0, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(14, 4.5, 6, 6, -90, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(15, 13.5, 7, 11, 0, 90, Arc2D.OPEN));
                break;
            }
            case CLIPBOARD: {
                g.draw(new RoundRectangle2D.Double(5, 4, 14, 18, 3, 3));
                g.draw(new RoundRectangle2D.Double(9, 2, 6, 4, 2, 2));
                Path2D p = new Path2D.Double();
                p.moveTo(8.5, 14);
                p.lineTo(11, 16.5);
                p.lineTo(15.5, 11.5);
                g.draw(p);
                break;
            }
            case CHART: {
                g.draw(new Line2D.Double(4, 20, 20, 20));
                g.draw(new Line2D.Double(7, 16, 7, 12));
                g.draw(new Line2D.Double(12, 16, 12, 6));
                g.draw(new Line2D.Double(17, 16, 17, 9));
                break;
            }
            case LOGOUT: {
                Path2D p = new Path2D.Double();
                p.moveTo(10, 4);
                p.lineTo(5, 4);
                p.lineTo(5, 20);
                p.lineTo(10, 20);
                g.draw(p);
                g.draw(new Line2D.Double(10, 12, 20, 12));
                Path2D a = new Path2D.Double();
                a.moveTo(16, 8);
                a.lineTo(20, 12);
                a.lineTo(16, 16);
                g.draw(a);
                break;
            }
            case BACK: {
                g.draw(new Line2D.Double(19, 12, 5, 12));
                Path2D a = new Path2D.Double();
                a.moveTo(11, 6);
                a.lineTo(5, 12);
                a.lineTo(11, 18);
                g.draw(a);
                break;
            }
            case ARROW_RIGHT: {
                g.draw(new Line2D.Double(5, 12, 19, 12));
                Path2D a = new Path2D.Double();
                a.moveTo(13, 6);
                a.lineTo(19, 12);
                a.lineTo(13, 18);
                g.draw(a);
                break;
            }
            case POWER: {
                g.draw(new Arc2D.Double(4, 5, 16, 16, 125, 290, Arc2D.OPEN));
                g.draw(new Line2D.Double(12, 3, 12, 11));
                break;
            }
            case REFRESH: {
                g.draw(new Arc2D.Double(4, 4, 16, 16, 40, 280, Arc2D.OPEN));
                Path2D a = new Path2D.Double();
                a.moveTo(19.5, 3.5);
                a.lineTo(19, 8.5);
                a.lineTo(14, 8);
                g.draw(a);
                break;
            }
            case PLUS: {
                g.draw(new Line2D.Double(12, 5, 12, 19));
                g.draw(new Line2D.Double(5, 12, 19, 12));
                break;
            }
            case X: {
                g.draw(new Line2D.Double(6, 6, 18, 18));
                g.draw(new Line2D.Double(18, 6, 6, 18));
                break;
            }
            case SEARCH: {
                g.draw(new Ellipse2D.Double(4, 4, 12, 12));
                g.draw(new Line2D.Double(14.5, 14.5, 20, 20));
                break;
            }
            case MAIL: {
                g.draw(new RoundRectangle2D.Double(3, 5, 18, 14, 3, 3));
                Path2D p = new Path2D.Double();
                p.moveTo(3.5, 6.5);
                p.lineTo(12, 13);
                p.lineTo(20.5, 6.5);
                g.draw(p);
                break;
            }
            case LOCK: {
                g.draw(new RoundRectangle2D.Double(5, 11, 14, 10, 3, 3));
                g.draw(new Arc2D.Double(8, 4, 8, 12, 0, 180, Arc2D.OPEN));
                g.draw(new Line2D.Double(8, 10, 8, 11));
                g.draw(new Line2D.Double(16, 10, 16, 11));
                break;
            }
            case USER: {
                g.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                g.draw(new Arc2D.Double(4.5, 14, 15, 14, 0, 180, Arc2D.OPEN));
                break;
            }
            case PHONE: {
                g.draw(new RoundRectangle2D.Double(7, 2.5, 10, 19, 3, 3));
                g.draw(new Line2D.Double(11, 18, 13, 18));
                break;
            }
            case CHECK: {
                Path2D p = new Path2D.Double();
                p.moveTo(5, 12.5);
                p.lineTo(10, 17.5);
                p.lineTo(19, 7);
                g.draw(p);
                break;
            }
            case SHIELD: {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 2.5);
                p.lineTo(20, 5.5);
                p.curveTo(20, 13, 17.5, 18.5, 12, 21.5);
                p.curveTo(6.5, 18.5, 4, 13, 4, 5.5);
                p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(12, 8, 12, 15));
                g.draw(new Line2D.Double(8.5, 11.5, 15.5, 11.5));
                break;
            }
            case MAP_PIN: {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 21.5);
                p.curveTo(6, 15, 4.5, 12, 4.5, 9.5);
                p.curveTo(4.5, 5.3, 7.8, 2.5, 12, 2.5);
                p.curveTo(16.2, 2.5, 19.5, 5.3, 19.5, 9.5);
                p.curveTo(19.5, 12, 18, 15, 12, 21.5);
                p.closePath();
                g.draw(p);
                g.draw(new Ellipse2D.Double(9.5, 7, 5, 5));
                break;
            }
            case CLOCK: {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                Path2D p = new Path2D.Double();
                p.moveTo(12, 7);
                p.lineTo(12, 12);
                p.lineTo(15.5, 14);
                g.draw(p);
                break;
            }
            case INFO: {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.draw(new Line2D.Double(12, 11, 12, 16.5));
                g.fill(new Ellipse2D.Double(10.9, 6.9, 2.2, 2.2));
                break;
            }
            default:
                break;
        }
    }
}
