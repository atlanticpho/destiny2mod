import com.atlanticpho.destiny2mod.client.render.EmissionCoverageTextures;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Pure pixel contract of the production converter; no Minecraft/GL instance is started. */
public final class EmissionCoverageChecks {
    public static void main(String[] args) throws Exception {
        int[] samples={0,0xff000000,0x01000000,0x80000000,0xff000001,0xff010000,0xff00ff00,0x00ffffff,0xffffffff,0x7f123456};
        int checked=0;
        for(int pixel:samples) {
            int got=EmissionCoverageTextures.coveragePixel(pixel);
            int expected=(pixel&0xffffff)==0?0:pixel;
            if(got!=expected || EmissionCoverageTextures.coveragePixel(got)!=got) throw new AssertionError("coverage/idempotence");
            checked++;
        }
        var image=ImageIO.read(Path.of(args[0]).toFile()); long removed=0,retainedColored=0,transparent=0;
        for(int y=0;y<image.getHeight();y++) for(int x=0;x<image.getWidth();x++) {
            int original=image.getRGB(x,y),got=EmissionCoverageTextures.coveragePixel(original);
            if((original&0xffffff)!=0) {
                if(got!=original)throw new AssertionError("colored E RGB/alpha changed");
                retainedColored++;
            } else if((original>>>24)!=0) {
                if(got!=0)throw new AssertionError("black E still has coverage"); removed++;
            } else {if(got!=original)throw new AssertionError("transparent E changed");transparent++;}
        }
        if(removed!=2507014L)throw new AssertionError("actual mountaintop black contribution count drift: "+removed);
        System.out.println("EmissionCoverageChecks passed; examples="+checked+", pixels="+(long)image.getWidth()*image.getHeight()
            +", blackCoverageRemoved="+removed+", coloredPixelsExactlyPreserved="+retainedColored+", transparentBlackUnchanged="+transparent);
    }
}
