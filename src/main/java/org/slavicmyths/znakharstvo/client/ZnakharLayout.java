package org.slavicmyths.znakharstvo.client;

/** GUI-space geometry shared by drawing, hit testing and JEI exclusion areas.
 * Never overlays the book on the crafting table. At reduced widths the category rail
 * switches to icons (with tooltips) and the recipe grid uses fewer columns.
 */
public record ZnakharLayout(int tableX,int top,int bookX,int bookWidth,
                            int categoryWidth,int columns,int height) {
    public static final int TABLE_W=224, TABLE_H=230, GAP=4, MARGIN=4;
    public static final int ROWS=7, CELL=21, GRID_Y=45, CATEGORY_Y=44, CATEGORY_STEP=19;
    public static final int BOOK_MAX=270, BOOK_MIN=69;
    public static ZnakharLayout of(int width,int height,boolean open){
        int top=Math.max(0,(height-TABLE_H)/2);
        int bw=Math.min(BOOK_MAX,Math.max(BOOK_MIN,width-TABLE_W-GAP-MARGIN*2));
        int cat=bw>=166?92:bw>=137?66:23;
        int cols=Math.max(1,(bw-(cat+9)-5)/CELL);
        if(!open)return new ZnakharLayout((width-TABLE_W)/2,top,0,bw,cat,cols,TABLE_H);
        int total=bw+GAP+TABLE_W;
        int x=Math.max(0,(width-total)/2);
        return new ZnakharLayout(x+bw+GAP,top,x,bw,cat,cols,TABLE_H);
    }
    public int gridX(){return categoryWidth+9;}
    public int gridWidth(){return columns*CELL;}
    public int perPage(){return columns*ROWS;}
    public int filterWidth(){return bookWidth>=137?39:23;}
    public int filterX(){return bookWidth-filterWidth()-7;}
    public int searchWidth(){return filterX()-10;}
    public int closeX(){return bookWidth-20;}
    public int previousX(){return gridX();}
    public int nextX(){return gridX()+gridWidth()-14;}
    public int pageCenter(){return gridX()+gridWidth()/2;}
    public int pageY(){return 198;}
    public boolean compact(){return categoryWidth==23;}
    public int pageLabelY(){return columns==1?pageY()-12:pageY()+5;}
    public int prevY(){return pageY();}
    public int nextY(){return columns==1?pageY()+18:pageY();}
    public boolean containsBook(double x,double y){return x>=bookX&&x<bookX+bookWidth&&y>=top&&y<top+height;}
}
