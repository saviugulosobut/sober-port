# Terceiro lote: barcos, fontes do tema, pacotes e casts (pode rodar varias vezes)
import pathlib
import re

raiz = pathlib.Path('src/main/java')
for arq in raiz.rglob('*.java'):
    nome = arq.name
    if 'dev/sober/compat' in arq.as_posix():
        continue
    original = f = arq.read_text(encoding='utf-8')

    if nome in ('BoatNoclip.java', 'BoatNoclipMixin.java'):
        f = f.replace('.field_5960', '.noClip').replace('.method_5829()', '.getBoundingBox()')
        f = f.replace('.method_5626(', '.isConnectedThroughVehicle(').replace('.method_5642()', '.getControllingPassenger()')
    if nome in ('BoatNoclipMixin.java', 'EntityControlBoatMixin.java'):
        f = f.replace('(BoatEntity)this', '(BoatEntity)(Object)this')
    if nome == 'Theme.java':
        f = f.replace('class_11719.field_61972', 'net.minecraft.text.Style.DEFAULT_FONT_ID')
        f = re.sub(r'import net\.minecraft\.class_11719(\.\w+)?;\n', '', f)
        f = re.sub(r'\bclass_11719\b', 'net.minecraft.util.Identifier', f)
    if nome == 'Gfx.java':
        f = f.replace('VertexFormats.field_1576', 'VertexFormats.POSITION_COLOR').replace('.comp_752()', '.mode()')
    if nome == 'DropdownScreen.java':
        f = f.replace('new ChatScreen("", false)', 'new ChatScreen("")')
    if nome == 'AutoTool.java':
        f = re.sub(r'(?<!\)\))var5\.getEntry\((Enchantments\.\w+)\)\.orElseThrow\(\)',
                   r'(net.minecraft.registry.entry.RegistryEntry<net.minecraft.enchantment.Enchantment>)(Object)var5.getEntry(\1).orElseThrow()', f) if '(Object)var5' not in f else f
    if nome == 'VelocityMixin.java':
        f = f.replace('packet.method_73085()', 'new net.minecraft.util.math.Vec3d(packet.getVelocityX(), packet.getVelocityY(), packet.getVelocityZ())')
        f = f.replace('!packet.comp_2884().isEmpty()', '(packet.getPlayerVelocityX() != 0 || packet.getPlayerVelocityY() != 0 || packet.getPlayerVelocityZ() != 0)')
    if nome == 'HudClock.java':
        f = f.replace('packet.comp_3219()', 'packet.getTime()')
    if nome == 'StrafeSpeedMode.java':
        f = f.replace('.method_61415(', '.getYaw(')
    if nome == 'BaseFindingPort.java':
        for m in ('isActive()', 'setEnabled(false)', 'setEnabledSilently(false)'):
            f = f.replace(f' var0x.{m}', f' ((dev.sober.module.Module)var0x).{m}').replace(f'(var0x.{m}', f'(((dev.sober.module.Module)var0x).{m}')

    if f != original:
        arq.write_text(f, encoding='utf-8')
