"""Original-frame SVG annotations; photographs are referenced without alteration.

Points are hand-marked image-space estimates, NOT image-generator output or
recovered 3D bones. The occlusion flags are part of the annotation data.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json

ROOT=_project_path(Path(__file__)).resolve().parents[1]
OUT=_project_path(ROOT/'art/motion_reference/hunter_20260913')
NAMES=['head','neck','chest','waist','pelvis','leftShoulder','leftElbow','leftWrist',
       'rightShoulder','rightElbow','rightWrist','leftHip','leftKnee','leftAnkle',
       'rightHip','rightKnee','rightAnkle']
# Pixel positions within the ORIGINAL 760x560 crop (840,540). Never fit the
# photograph to an expected animation. Ambiguous cape/armour landmarks are dashed.
MARKS={
14:([(212,151),(255,181),(297,204),(351,226),(418,244),(246,206),(158,230),(76,202),(287,150),(368,102),(491,80),(416,260),(549,268),(683,266),(434,223),(565,220),(681,235)],'chest waist pelvis leftHip leftKnee leftAnkle rightHip rightKnee rightAnkle','侧面展开；腰线开始卷起'),
15:([(207,203),(246,236),(297,251),(354,258),(418,263),(242,264),(157,289),(95,271),(275,211),(366,150),(466,121),(416,278),(552,289),(689,280),(434,244),(564,247),(685,255)],'chest waist pelvis leftHip leftKnee leftAnkle rightHip rightKnee rightAnkle','头部下降；胸与髋尚未一起收紧'),
16:([(215,268),(257,285),(302,282),(358,268),(414,260),(261,311),(220,341),(177,383),(280,247),(354,181),(443,154),(419,279),(556,280),(698,250),(422,242),(561,244),(690,247)],'neck chest waist pelvis leftShoulder leftHip leftKnee leftAnkle rightHip rightKnee rightAnkle','头肩继续下降；腿仍在后方'),
17:([(282,416),(296,378),(317,341),(360,313),(404,290),(299,396),(343,398),(398,380),(288,322),(328,235),(384,217),(408,314),(501,329),(631,259),(414,282),(487,277),(566,251)],'head neck chest waist pelvis leftShoulder leftElbow leftWrist rightShoulder rightElbow rightWrist leftHip rightHip rightKnee','头肩接近地面；髋部开始越过肩部'),
18:([(329,443),(352,409),(356,377),(380,341),(405,319),(328,414),(288,428),(293,461),(381,402),(425,446),(478,451),(417,338),(515,400),(562,292),(402,301),(474,283),(571,259)],'head neck chest waist pelvis leftShoulder leftElbow leftWrist rightShoulder leftHip leftKnee leftAnkle rightHip rightKnee','收头卷背；膝盖才开始收拢'),
19:([(424,450),(393,433),(360,418),(360,381),(388,347),(327,422),(300,463),(320,479),(396,429),(454,453),(497,453),(404,357),(500,438),(480,324),(385,327),(433,282),(533,243)],'head neck chest waist pelvis leftShoulder leftElbow leftWrist rightShoulder leftHip leftKnee leftAnkle rightHip rightKnee','头肩越过最低点；背部承接翻滚'),
20:([(514,388),(485,411),(456,431),(418,417),(388,381),(435,421),(355,446),(295,467),(480,431),(538,469),(550,391),(381,363),(467,282),(491,228),(410,379),(550,319),(388,289)],'neck chest waist pelvis leftShoulder leftElbow leftWrist leftHip leftKnee leftAnkle rightHip rightKnee','背部向下；双腿越过髋部'),
21:([(528,372),(502,415),(474,437),(430,436),(395,408),(460,422),(383,451),(335,469),(499,443),(539,490),(533,417),(381,390),(460,271),(412,229),(414,408),(460,307),(288,339)],'neck chest waist pelvis leftShoulder leftElbow leftWrist rightWrist leftHip leftKnee leftAnkle rightHip rightKnee','背部落低；腿从头侧向前送出'),
22:([(549,340),(527,381),(493,410),(451,429),(409,428),(473,384),(419,379),(387,393),(526,401),(527,458),(466,415),(395,404),(495,266),(390,265),(422,422),(414,329),(281,369)],'neck chest waist pelvis leftShoulder leftElbow leftWrist leftHip leftKnee leftAnkle rightHip rightKnee','背到髋的接触过渡；腿逐步下落'),
26:([(499,288),(509,327),(484,365),(466,405),(426,452),(550,359),(572,404),(557,450),(487,355),(433,388),(350,390),(451,440),(368,418),(203,463),(410,441),(330,377),(204,455)],'neck chest waist pelvis leftShoulder leftElbow leftWrist leftHip leftKnee leftAnkle rightHip rightKnee','恢复参考：髋部落低，腿伸出后起身')
}
EDGES=[('head','neck','spine'),('neck','chest','spine'),('chest','waist','spine'),('waist','pelvis','spine'),
       ('leftShoulder','rightShoulder','spine'),('leftHip','rightHip','spine')]
for side in ('left','right'):
    EDGES += [('neck',side+'Shoulder','spine'),(side+'Shoulder',side+'Elbow',side),(side+'Elbow',side+'Wrist',side),
              ('pelvis',side+'Hip','spine'),(side+'Hip',side+'Knee',side),(side+'Knee',side+'Ankle',side)]

def main():
    frames=json.loads((OUT/'fullframes/gambler_left/frames.json').read_text())['frames']
    data={'method':'Manual image-space visual trace; uncertain/occluded joints dashed. No recovered 3D data.',
          'crop':[840,540,760,560],'edges':EDGES,'frames':[]}
    for n,(points,uncertain,note) in MARKS.items():
        assert len(points)==len(NAMES)
        data['frames'].append({'sequence':n,'time':frames[n]['time_seconds'],
            'relative':frames[n]['time_seconds']-54.1765,'image':f'fullframes/gambler_left/frame_{n:04}.jpg',
            'note':note,'uncertain':uncertain.split(),'points':{name:[x+840,y+540] for name,(x,y) in zip(NAMES,points)}})
    (OUT/'gambler_left_trace.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    template=_project_path(Path(__file__)).with_name('gambler_trace_viewer.html').read_text(encoding='utf-8')
    (OUT/'骨架对照.html').write_text(template.replace('/*TRACE_DATA*/',json.dumps(data,ensure_ascii=False)),encoding='utf-8')
    print(OUT/'骨架对照.html')

if __name__=='__main__':main()
