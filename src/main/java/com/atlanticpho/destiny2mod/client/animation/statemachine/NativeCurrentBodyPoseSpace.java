package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import java.util.List;

/** Original 3E0870 mode3 authored triangles with nearest boundary projection. */
public final class NativeCurrentBodyPoseSpace {
    public record Sample(int frame,float weight) {}
    private final float[][] points;
    private final int[][] triangles;
    private final double[][] edges;
    public NativeCurrentBodyPoseSpace(JsonObject source){
        var coordinates=source.getAsJsonArray("source_points");var faces=source.getAsJsonArray("source_triangles");
        points=new float[coordinates.size()][2];triangles=new int[faces.size()][3];
        for(int i=0;i<points.length;i++)for(int j=0;j<2;j++)points[i][j]=coordinates.get(i).getAsJsonArray().get(j).getAsFloat();
        for(int i=0;i<triangles.length;i++)for(int j=0;j<3;j++){
            int index=faces.get(i).getAsJsonArray().get(j).getAsInt();
            if(index<0||index>=points.length)throw new IllegalArgumentException("Pose-space source triangle out of range");triangles[i][j]=index;
        }
        edges=new double[triangles.length][5];
        for(int i=0;i<triangles.length;i++){
            var triangle=triangles[i];var a=points[triangle[0]];var b=points[triangle[1]];var c=points[triangle[2]];
            var e=edges[i];e[0]=a[0]-c[0];e[1]=a[1]-c[1];e[2]=b[0]-c[0];e[3]=b[1]-c[1];e[4]=e[0]*e[3]-e[1]*e[2];
        }
    }
    public List<Sample> sample(float x,float y){
        if(!Float.isFinite(x)||!Float.isFinite(y))throw new IllegalArgumentException("Nonfinite native pose-space input");
        double closest=Double.POSITIVE_INFINITY;int first=-1,second=-1;double fraction=0;
        for(int face=0;face<triangles.length;face++){
            var triangle=triangles[face];var c=points[triangle[2]];var e=edges[face];
            double ax=e[0],ay=e[1],bx=e[2],by=e[3],det=e[4];
            double px=x-c[0],py=y-c[1],wa=(px*by-py*bx)/det,wb=(ax*py-ay*px)/det,wc=1-wa-wb;
            if(Math.min(wa,Math.min(wb,wc))>=-1e-7){
                wa=Math.max(0,wa);wb=Math.max(0,wb);wc=Math.max(0,wc);double total=wa+wb+wc;
                // 3E0870 publishes the largest source first. Insert after ties
                // to preserve authored order for equal float weights.
                Sample high=null,middle=null,low=null;
                for(int k=0;k<3;k++){
                    double weight=k==0?wa:k==1?wb:wc;
                    if(weight<=1e-7)continue;
                    var sample=new Sample(triangle[k],(float)(weight/total));
                    if(high==null||sample.weight>high.weight){low=middle;middle=high;high=sample;}
                    else if(middle==null||sample.weight>middle.weight){low=middle;middle=sample;}
                    else low=sample;
                }
                if(low!=null)return List.of(high,middle,low);
                return middle==null?List.of(high):List.of(high,middle);
            }
            for(int edge=0;edge<3;edge++){
                int i=triangle[edge],j=triangle[(edge+1)%3];var start=points[i];var end=points[j];double dx=end[0]-start[0],dy=end[1]-start[1];
                double t=Math.clamp(((x-start[0])*dx+(y-start[1])*dy)/(dx*dx+dy*dy),0,1);
                double ex=start[0]+dx*t-x,ey=start[1]+dy*t-y,distance=ex*ex+ey*ey;
                if(distance<closest){closest=distance;first=i;second=j;fraction=t;}
            }
        }
        if(fraction<=1e-7)return List.of(new Sample(first,1));
        if(fraction>=1-1e-7)return List.of(new Sample(second,1));
        return List.of(new Sample(first,(float)(1-fraction)),new Sample(second,(float)fraction));
    }
}
