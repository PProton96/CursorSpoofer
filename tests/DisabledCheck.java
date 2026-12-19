import arc.Core;
import arc.Settings;
import mindustry.gen.ClientSnapshotCallPacket;
import mindustry.net.Net.NetProvider;
import java.lang.reflect.Proxy;
import pproton.CursorSpooferMod;

public class DisabledCheck {
    public static void main(String[] args) throws Exception {
        Core.settings = new Settings();
        CursorSpooferMod.setEnabled(false);
        ClientSnapshotCallPacket packet = new ClientSnapshotCallPacket();
        packet.pointerX=123;
        packet.pointerY=456;
        int[] count={0};
        NetProvider provider=(NetProvider)Proxy.newProxyInstance(NetProvider.class.getClassLoader(),
            new Class<?>[]{NetProvider.class}, (proxy, method, params)->{
                if(!method.getName().equals("sendClient") || params[0]!=packet || !params[1].equals(count[0]==1))
                    throw new AssertionError("Unexpected delivery");
                count[0]++;
                return null;
            });
        java.lang.reflect.Constructor<?> ctr=Class.forName("pproton.CursorSpooferMod$SnapshotMaskingProvider").getDeclaredConstructor(NetProvider.class);
        ctr.setAccessible(true);
        NetProvider wrapper=(NetProvider)ctr.newInstance(provider);
        wrapper.sendClient(packet,false);
        wrapper.sendClient(packet,true);
        if(count[0]!=2 || packet.pointerX!=123 || packet.pointerY!=456)
            throw new AssertionError(count[0]+" of 2 disabled snapshots forwarded, expected 2 unchanged");
        System.out.println("PASS disabled, 2 of 2 updates forwarded unchanged, reliability preserved");
    }
}
