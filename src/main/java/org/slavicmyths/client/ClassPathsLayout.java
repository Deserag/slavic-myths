package org.slavicmyths.client;

/** Geometry shared by renderer, pointer handling and offline regression. */
public record ClassPathsLayout(int top,int bottom,int pathY,int tabsY,int statusY,int rowHeight,int cell,int listHeader,ClassTreeViewport.Rect list,ClassTreeViewport.Rect details){
    public static ClassPathsLayout create(int width,int height,boolean skills){
        boolean compact=height<240,shortView=height<205;
        int pathY=compact?17:20,tabsY=compact?39:44,statusY=compact?61:67,top=compact?73:79,bottom=height-(skills?43:8);
        int dock=Math.min(225,Math.max(108,width*39/100)),left=Math.max(70,width-dock-22);
        var list=new ClassTreeViewport.Rect(8,top,left,Math.max(24,bottom-top));
        var details=new ClassTreeViewport.Rect(list.right()+6,top,width-list.right()-14,list.height());
        int header=38,cell=Math.max(14,Math.min(shortView?16:compact?22:26,(left-54)/5));
        return new ClassPathsLayout(top,bottom,pathY,tabsY,statusY,shortView?24:compact?26:32,cell,header,list,details);
    }
    public int rowCount(){return Math.max(1,(list.height()-listHeader)/rowHeight);}
    public int rowTop(){return list.y()+listHeader;}
    public int iconStart(){return list.right()-7-4*(cell+3);}
    public ClassTreeViewport.Rect icon(int row,int column){return new ClassTreeViewport.Rect(iconStart()+column*(cell+3),rowTop()+row*rowHeight+1,cell,cell);}
    public static ClassTreeViewport.Rect slot(int width,int height,int index){
        int cell=28,gap=5,start=(width-4*cell-3*gap)/2;
        return new ClassTreeViewport.Rect(start+index*(cell+gap),height-33,cell,cell);
    }
}
