from pathlib import Path
p=Path('tools/tests/ClothChecks.java');s=p.read_text();a='            count++;';s=s.replace(a,'''            Vector3f[][] settled=new Vector3f[3][];int run=0;
            for(int fps:new int[]{30,60,144}){
                var test=new ClothSimulation(rows,cols,json.get("closed").getAsBoolean(),rest);
                for(int frame=0;frame<=fps*7;frame++){
                    double t=frame/(double)fps;float yaw=t<3?(float)Math.sin(t*3)*1.5f:0;
                    var m=new Matrix4f().translation(0,1.41f,0).rotateY(yaw).scale(-.9375f,-.9375f,.9375f);
                    test.update(t,new Vector3f(),m,List.of(),new Vector3f(),false);
                    if(frame>fps*6)for(int i=cols;i<rest.size();i++)check(test.positions()[i].distance(new Vector3f(rest.get(i)).mulPosition(m))<.4f,"Failed to settle after stop at "+fps+" FPS");
                }
                settled[run++]=Arrays.stream(test.positions()).map(Vector3f::new).toArray(Vector3f[]::new);
            }
            for(int i=0;i<rest.size();i++)for(int f=1;f<3;f++)check(settled[0][i].distance(settled[f][i])<.06f,"Frame-rate-dependent settling");
            count++;''');p.write_text(s)
