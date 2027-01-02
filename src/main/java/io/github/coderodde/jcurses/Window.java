package io.github.coderodde.jcurses;

import static io.github.coderodde.jcurses.WindowBorderCorner.Location.BOTTOM_LEFT;
import static io.github.coderodde.jcurses.WindowBorderCorner.Location.BOTTOM_RIGHT;
import static io.github.coderodde.jcurses.WindowBorderCorner.Location.TOP_LEFT;
import static io.github.coderodde.jcurses.WindowBorderCorner.Location.TOP_RIGHT;
import static io.github.coderodde.jcurses.WindowBorderLine.Position.LEFT;
import static io.github.coderodde.jcurses.WindowBorderLine.Position.TOP;
import static io.github.coderodde.jcurses.WindowBorderLine.Thickness.DOUBLE;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import javafx.scene.paint.Color;

/**
 *
 * @author rodio
 */
public class Window {

    private static final int MINIMUM_WIDTH  = 4;
    private static final int MINIMUM_HEIGHT = 4;
    
    public static final char CHAR_SINGLE_HORIZONTAL = '\u2500';
    public static final char CHAR_DOUBLE_HORIZONTAL = '\u2550';
    public static final char CHAR_SINGLE_VERTICAL   = '\u2502';
    public static final char CHAR_DOUBLE_VERTICAL   = '\u2551';

    private int startX;
    private int startY;
    private int height;
    private int width;
    private int minHeight;
    private int maxHeight;
    private int minWidth;
    private int maxWidth;
    private boolean resizable = true;

    private CharBuffer  charBuffer;
    private ColorBuffer colorBuffer;

    private WindowBorderLine windowBorderTop;
    private WindowBorderLine windowBorderRight;
    private WindowBorderLine windowBorderBottom;
    private WindowBorderLine windowBorderLeft;
    
    private WindowBorderCorner windowBorderCornerTopLeft;
    private WindowBorderCorner windowBorderCornerTopRight;
    private WindowBorderCorner windowBorderCornerBottomLeft;
    private WindowBorderCorner windowBorderCornerBottomRight;

    private final VirtualTerminal terminal;

    public Window(VirtualTerminal terminal,
                  int             width, 
                  int             height) {

        this.terminal   = Objects.requireNonNull(terminal);
        this.width      = Math.max(MINIMUM_WIDTH,  width);
        this.height     = Math.max(MINIMUM_HEIGHT, height);
        
        minWidth  = MINIMUM_WIDTH;
        minHeight = MINIMUM_HEIGHT;
        
        maxWidth  = Integer.MAX_VALUE;
        maxHeight = Integer.MAX_VALUE;

        charBuffer  = new CharBuffer (this.width, this.height);
        colorBuffer = new ColorBuffer(this.width, this.height); 
    }
    
    public void setResizable(boolean resizable) {
        this.resizable = resizable;
    }

    public int getWidth() {
        return width;
    }
    
    public int getHeight() {
        return height;
    }
    
    public boolean isResizable() {
        return resizable;
    }
    
    public void setWidth(int width) {
        resize(width, height);
    }
    
    public void setHeight(int height) {
        resize(width, height);
    }
    
    public void resize(int width, int height) {
        if (!resizable) {
            return;
        }
        
        resizeImpl(Math.clamp(width,  minWidth,  maxWidth),
                   Math.clamp(height, minHeight, maxHeight));
    }
    
    public int getMinWidth() {
        return minWidth;
    }
    
    public int getMaxWidth() {
        return maxWidth;
    }
    
    public int getMinHeight() {
        return minHeight;
    }
    
    public int getMaxHeight() {
        return maxHeight;
    }
    
    public int getStartX() {
        return startX;
    }
    
    public int getStartY() {
        return startY;
    }
    
    public boolean containsTopBorderCell(int x, int y) {
        return windowBorderTop != null 
                && y == startY
                && x >= startX
                && x < startX + width;
    }
    
    public void setMinWidth(int minWidth) {
        this.minWidth = Math.max(MINIMUM_WIDTH, minWidth);
        this.maxWidth = Math.max(this.minWidth, this.maxWidth);
        
        resizeImpl(Math.clamp(width, this.minWidth, this.maxWidth), height);
    }
    
    public void setMaxWidth(int maxWidth) {
        this.maxWidth = Math.max(MINIMUM_WIDTH, maxWidth);
        this.minWidth = Math.min(this.minWidth, this.maxWidth);
        
        resizeImpl(Math.clamp(width, this.minWidth, this.maxWidth), height);
    }
    
    public void setMinHeight(int minHeight) {
        this.minHeight = Math.max(MINIMUM_HEIGHT, minHeight);
        this.maxHeight = Math.max(this.minHeight, this.maxHeight);
        
        resizeImpl(width,
                   Math.clamp(height, this.minHeight, this.maxHeight));
    }
    
    public void setMaxHeight(int maxHeight) {
        this.maxHeight = Math.max(MINIMUM_HEIGHT, maxHeight);
        this.minHeight = Math.min(this.minHeight, this.maxHeight);
        
        resizeImpl(width,
                   Math.clamp(height, this.minHeight, this.maxHeight));
    }
    
    public void setWindowBorderTop(WindowBorderLine border) {
        windowBorderTop = border;
    }

    public void setWindowBorderRight(WindowBorderLine border) {
        windowBorderRight = border;
    }

    public void setWindowBorderBottom(WindowBorderLine border) {
        windowBorderBottom = border;
    }

    public void setWindowBorderLeft(WindowBorderLine border) {
        windowBorderLeft = border;
    }
    
    public void setWindowBorderCornerTopLeft(WindowBorderCorner topLeft) {
        windowBorderCornerTopLeft = topLeft;
    }
    
    public void setWindowBorderCornerTopRight(WindowBorderCorner topRight) {
        windowBorderCornerTopRight = topRight;
    }
    
    public void setWindowBorderCornerBottomLeft(WindowBorderCorner bottomLeft) {
        windowBorderCornerBottomLeft = bottomLeft;
    }
    
    public void setWindowBorderCornerBottomRight(WindowBorderCorner bottomRight) {
        windowBorderCornerBottomRight = bottomRight;
    }

    public void moveTo(int x, int y) {
        startX = x;
        startY = y;
    }

    public boolean containsCell(int x, int y) {
        return startX <= x && x < startX + width &&
               startY <= y && y < startY + height;
    }

    public void draw() {
        for (int row = 0; row < height; ++row) {
            for (int column = 0; column < width; ++column) {
                int x = startX + column;
                int y = startY + row;
                
                if (!terminal.containsCell(x, y)) {
                    continue;
                }
                
                terminal.getCharacterBuffer()
                        .set(y,
                             x, 
                             charBuffer.get(row, column));
                
                terminal.getColorBuffer()
                        .setBackgroundColor(
                                y, 
                                x, 
                                colorBuffer.getBackgroundColor(row, column));
                
                terminal.getColorBuffer()
                        .setForegroundColor(
                                y, 
                                x, 
                                colorBuffer.getForegroundColor(row, column));
            }
        }
        
        printWindowBorders();
    }
    
    public CharBuffer getCharacterBuffer() {
        return charBuffer;
    }
    
    public ColorBuffer getColorBuffer() {
        return colorBuffer;
    }
    
    public List<WindowBorderLine> getWindowBorderLineList() {
        
        return Collections.unmodifiableList(Arrays.asList(windowBorderTop,
                                                          windowBorderRight,
                                                          windowBorderBottom,
                                                          windowBorderLeft));
    }
    
    public List<WindowBorderCorner> getWindowBorderCornerList() {
        return Collections.unmodifiableList(
                Arrays.asList(windowBorderCornerTopLeft,
                              windowBorderCornerTopRight,
                              windowBorderCornerBottomLeft,
                              windowBorderCornerBottomRight));
    }

    private void printWindowBorders() {
        printWindowBorderLines();
        printWindowBorderCorners();
    }

    private void printWindowBorderLines() {
        printWindowBorderLine(windowBorderTop);
        printWindowBorderLine(windowBorderRight);
        printWindowBorderLine(windowBorderBottom);
        printWindowBorderLine(windowBorderLeft);
    }
    
    private void printWindowBorderLine(WindowBorderLine border) {
        if (border == null) {
            return;
        }
        
        boolean isDouble = border.thickness() == DOUBLE;
        
        switch (border.position()) {
            case TOP, BOTTOM -> {
                int row = border.position() == TOP ? 0 : height - 1;
                
                char ch = isDouble
                        ? CHAR_DOUBLE_HORIZONTAL
                        : CHAR_SINGLE_HORIZONTAL;
                
                for (int column = 1; column < width - 1; ++column) {
                    paintBorderCell(row,
                                    column,
                                    ch,
                                    border.backgroundColor(),
                                    border.foregroundColor());
                }
            }
            
            case LEFT, RIGHT -> {
                int column = border.position() == LEFT 
                           ? 0
                           : width - 1;
                
                char ch = isDouble 
                        ? CHAR_DOUBLE_VERTICAL
                        : CHAR_SINGLE_VERTICAL;
                
                for (int row = 1; row < height - 1; ++row) {
                    paintBorderCell(row,
                                    column,
                                    ch,
                                    border.backgroundColor(),
                                    border.foregroundColor());
                }
            }
        }
    }

    private void printWindowBorderCorners() {
        printWindowBorderCorner(0,
                                0,
                                windowBorderTop,
                                windowBorderLeft,
                                windowBorderCornerTopLeft,
                                TOP_LEFT);
        
        printWindowBorderCorner(0,
                                width - 1,
                                windowBorderTop,
                                windowBorderRight,
                                windowBorderCornerTopRight,
                                TOP_RIGHT);
        
        printWindowBorderCorner(height - 1,
                                0,
                                windowBorderBottom,
                                windowBorderLeft,
                                windowBorderCornerBottomLeft,
                                BOTTOM_LEFT);
        
        printWindowBorderCorner(height - 1,
                                width - 1,
                                windowBorderBottom,
                                windowBorderRight,
                                windowBorderCornerBottomRight,
                                BOTTOM_RIGHT);
    }
    
    private void paintBorderCell(int    row, 
                                 int    column, 
                                 char   ch, 
                                 Color  backgroundColor,
                                 Color  foregroundColor) {
        
        int terminalRow    = startY + row;
        int terminalColumn = startX + column;
        
        if (!terminal.containsCell(terminalColumn, terminalRow)) {
            return;
        }
        
        terminal.getCharacterBuffer()
                .set(terminalRow, 
                     terminalColumn, 
                     ch);
        
        terminal.getColorBuffer()
                .setBackgroundColor(terminalRow, 
                                    terminalColumn, 
                                    backgroundColor);
        
        terminal.getColorBuffer()
                .setForegroundColor(terminalRow, 
                                    terminalColumn, 
                                    foregroundColor);
    }

    private void printWindowBorderCorner(
            int row, 
            int column, 
            WindowBorderLine horizontal, 
            WindowBorderLine vertical, 
            WindowBorderCorner corner,
            WindowBorderCorner.Location location) {
        
        Character ch = WindowBorderCorner.getCornerCharacter(horizontal,
                                                             vertical, 
                                                             location);
        
        if (ch == null) {
            return;
        }
        
        if (corner != null) {
            paintBorderCell(row,
                            column,
                            ch,
                            corner.backgroundColor(),
                            corner.foregroundColor());
            return;
        }
        
        WindowBorderLine colorSource = horizontal != null 
                                     ? horizontal
                                     : vertical;
        
        paintBorderCell(row,
                        column,
                        ch,
                        colorSource.backgroundColor(),
                        colorSource.foregroundColor());
    }
    
    private void resizeImpl(int newWidth, int newHeight) {
        if (newWidth == width && newHeight == height) {
            return;
        }
        
        CharBuffer newCharBuffer = new CharBuffer(newWidth,
                                                  newHeight);
        
        ColorBuffer newColorBuffer = new ColorBuffer(newWidth,
                                                     newHeight);
        
        int copyWidth  = Math.min(width,  newWidth);
        int copyHeight = Math.min(height, newHeight);
        
        for (int row = 0; row < copyHeight; ++row) {
            for (int column = 0; column < copyWidth; ++column) {
                
                newCharBuffer.set(row, 
                                  column, 
                                  charBuffer.get(row, column));
                
                newColorBuffer.setBackgroundColor(
                        row, 
                        column, 
                        colorBuffer.getBackgroundColor(row, column));
                
                newColorBuffer.setForegroundColor(
                        row, 
                        column,
                        colorBuffer.getForegroundColor(row, column));
            }
        }
        
        this.width       = newWidth;
        this.height      = newHeight;
        this.charBuffer  = newCharBuffer;
        this.colorBuffer = newColorBuffer;
    }
}
