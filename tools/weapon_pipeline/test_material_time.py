import json,subprocess,tempfile,unittest
from pathlib import Path
from reticle_material import decode,evaluate

class MaterialTimeTests(unittest.TestCase):
    def test_native_merge_stack_order_and_negative_fraction(self):
        for op,n in ((12,1),(13,2),(14,3)):
            vm=decode(dict(tfx_bytecode=[66,0,66,1,op,82,0],tfx_constants=[[1,2,3,4],[5,6,7,8]]))
            self.assertEqual(vm['status'],'decoded')
            self.assertEqual(evaluate(vm['outputs']['0']['expression'],{}),[1,2,3,4][:n]+[5,6,7,8][:4-n])
        vm=decode(dict(tfx_bytecode=[66,0,29,82,0],tfx_constants=[[-1.25,-.5,.75,2.125]]))
        self.assertEqual(evaluate(vm['outputs']['0']['expression'],{}),[.75,.5,.75,.125])

    def test_java_wander_matches_native_polynomial_reference(self):
        java=Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin')
        if not java.exists():self.skipTest('Java 21 required')
        repo=Path(__file__).resolve().parents[2]
        times=[-10,-.75,0,.1,1,3.5,100,43199]
        with tempfile.TemporaryDirectory() as folder:
            p=Path(folder)/'TimeCheck.java'
            p.write_text('''package com.atlanticpho.destiny2mod.client.render;
public class TimeCheck { public static void main(String[] args){ for(String a:args)System.out.println(NativeMaterialTime.wander(Double.parseDouble(a))); }}''')
            subprocess.run([str(java/'javac.exe'),'-d',folder,str(repo/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeMaterialTime.java'),str(p)],check=True,capture_output=True)
            out=subprocess.run([str(java/'java.exe'),'-cp',folder,'com.atlanticpho.destiny2mod.client.render.TimeCheck',*map(str,times)],check=True,capture_output=True,text=True)
            for t,v in zip(times,map(float,out.stdout.splitlines())):
                expected=evaluate(dict(op='wander',arg=dict(op='constant',value=[t]*4)),{})[0]
                self.assertAlmostEqual(v,expected,places=6)

if __name__=='__main__':unittest.main()
