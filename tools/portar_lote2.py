# Nomes que sobraram da versao nova (pode rodar varias vezes)
import pathlib
import re

SIMPLES = [
    ('.method_63680()', '.getName()'),
    ('.method_58695(', '.getOrDefault('),
    ('.method_58694(', '.get('),
    ('.method_63535(', '.get('),
    ('.field_6017', '.fallDistance'),
    ('.method_61966()', '.getRenderTickCounter()'),
    ('.method_61414(', '.getPitch('),
    ('ActionResult.field_5811', 'ActionResult.PASS'),
    ('EntityPredicates.field_52443', 'net.minecraft.entity.Entity::canHit'),
    ('.method_66281()', '.startFallFlying()'),
    ('EquipmentSlot.field_54086', 'EquipmentSlot.values()'),
    ('!blockState.isIn(BlockTags.field_63247)', 'true'),
    ('SoundCategory.field_61058', 'SoundCategory.MASTER'),
    ('CameraSubmersionType.field_60563', 'CameraSubmersionType.NONE'),
    ('Properties.field_12525', 'Properties.FACING'),
    ('.method_4495()', '.getScaleFactor()'),
    ('.method_25303(', '.drawTextWithShadow('),
    ('.method_71048()', '.draw()'),
    ('.method_27704(', '.withFont('),
    # entidades que nao existem na 1.21.1
    ('type == EntityType.CAMEL || type == EntityType.field_64132', 'type == EntityType.CAMEL'),
    ('type != EntityType.field_63289 && type != EntityType.field_63290', 'true'),
    ('type == EntityType.field_59668 ? this.happyGhasts.get() : false', 'false'),
]

SKINS = {'1626': 'texture', '1627': 'capeTexture', '1628': 'elytraTexture', '1629': 'model'}


def trocar_import(f, antigo, novo=''):
    return re.sub(rf'import {re.escape(antigo)};\n', f'import {novo};\n' if novo else '', f)


for arq in pathlib.Path('src/main/java').rglob('*.java'):
    nome = arq.name
    if 'dev/sober/compat' in arq.as_posix():
        continue
    original = f = arq.read_text(encoding='utf-8')

    for antigo, novo in SIMPLES:
        f = f.replace(antigo, novo)

    # barcos
    if 'class_10255' in f:
        f = trocar_import(f, 'net.minecraft.class_10255', 'net.minecraft.entity.vehicle.BoatEntity')
        f = re.sub(r'\bclass_10255\b', 'BoatEntity', f)

    # fontes: na 1.21.1 a fonte e so um Identifier
    if 'class_11721' in f:
        f = trocar_import(f, 'net.minecraft.class_11721', 'net.minecraft.util.Identifier')
        f = re.sub(r'new class_11721\((Identifier\.\w+\((?:[^()]|\([^()]*\))*\))\)', r'\1', f)
        f = re.sub(r'\bclass_11721\b', 'Identifier', f)
        if f.count('import net.minecraft.util.Identifier;\n') > 1:
            f = f.replace('import net.minecraft.util.Identifier;\n', '', 1)

    # cliques e dicas do chat
    f = re.sub(r'new class_10608\((?:java\.net\.)?URI\.create\(([^;]*?)\)\)\)',
               r'new net.minecraft.text.ClickEvent(net.minecraft.text.ClickEvent.Action.OPEN_URL, \1))', f)
    f = re.sub(r'new class_10613\(', 'new net.minecraft.text.HoverEvent(net.minecraft.text.HoverEvent.Action.SHOW_TEXT, ', f)
    f = re.sub(r'import net\.minecraft\.class_(2558|2568)\.class_\d+;\n', '', f)

    # perfis
    f = re.sub(r'(getGameProfile\(\)|getProfile\(\))\.id\(\)', r'\1.getId()', f)
    f = re.sub(r'(getGameProfile\(\)|getProfile\(\))\.name\(\)', r'\1.getName()', f)

    # explosao
    if 'comp_2883' in f:
        f = re.sub(r'(\w+)\.comp_2883\(\)', r'new net.minecraft.util.math.Vec3d(\1.getX(), \1.getY(), \1.getZ())', f)
        f = re.sub(r'(\w+)\.comp_4594\(\)', r'\1.getRadius()', f)

    f = re.sub(r'\((Boolean)\)(\w+)\.method_61767\((Properties\.\w+), false\)', r'\2.getOrEmpty(\3).orElse(false)', f)
    f = re.sub(r'LivingEntity\.method_63624\((player\.getEquippedStack\(equipmentSlot\)), equipmentSlot\)',
               r'(equipmentSlot == EquipmentSlot.CHEST && \1.isOf(net.minecraft.item.Items.ELYTRA) && net.minecraft.item.ElytraItem.isUsable(\1))', f)
    f = re.sub(r'getInventory\(\)\.method_61496\((\w+)\)\)', r'getInventory().selectedSlot = \1)', f)
    f = re.sub(r'\.method_46747\((Enchantments\.\w+)\)', r'.getEntry(\1).orElseThrow()', f)
    f = re.sub(r'new NativeImageBackedTexture\(\(\) -> [^;]*?, (this\.image|image)\)', r'new NativeImageBackedTexture(\1)', f)
    f = f.replace('super(var1::toString, var2);', 'super(var2);')
    f = re.sub(r'class_11900\.method_74698\(Identifier\.of\("sober", "main"\)\)', '"key.category.sober.main"', f)
    f = f.replace('import net.minecraft.class_11900;\n', '')

    # skins
    if nome in ('Username.java', 'Avatars.java', 'DropdownScreen.java'):
        f = re.sub(r'\.comp_1626\(\)\.comp_3627\(\)', '.texture()', f)
        f = re.sub(r'new SkinTextures\(skin\.comp_1626\(\), ', 'new SkinTextures(skin.comp_1626(), skin.textureUrl(), ', f)
        for numero, metodo in SKINS.items():
            f = f.replace(f'.comp_{numero}()', f'.{metodo}()')
        f = f.replace('class_7920.field_41122', 'SkinTextures.Model.SLIM')
        f = f.replace('import net.minecraft.class_7920;\n', '')

    # tipos perdidos pelo descompilador
    if nome in ('Targeting.java', 'Standing.java'):
        f = f.replace('if (this instanceof PlayerEntity p', 'if ((Object)this instanceof PlayerEntity p')
    f = f.replace('((ChunkGeneratorAccessor)SeedWorld.generator())', '((ChunkGeneratorAccessor)(Object)SeedWorld.generator())')
    f = f.replace('(M1605)var0;', '(M1605)(Object)var0;')
    if nome == 'SeedWorld.java':
        f = f.replace('NoiseConfig.create(lookup, ', 'NoiseConfig.create(lookup.createRegistryLookup(), ')
    if nome == 'DropdownScreen.java':
        f = f.replace('var7.merge(var10.category, 1, Integer::sum)', '((java.util.Map<Category, Integer>)var7).merge(var10.category, 1, Integer::sum)')
        f = f.replace('-var7.getOrDefault(var1, 0)', '-(Integer)var7.getOrDefault(var1, 0)')
        f = f.replace('var12 != null && false && (Boolean)null.get()', 'false')
    if nome == 'SettingsPane.java':
        f = f.replace('for (Setting var3 : MenuFace.rows(this.module))',
                      'for (Setting var3 : (Iterable<Setting>)(Iterable<?>)MenuFace.rows(this.module))')
        f = f.replace('(var2 instanceof StringSetting | var2 instanceof ItemSetting) * 0.11F',
                      '((var2 instanceof StringSetting | var2 instanceof ItemSetting) ? 0.11F : 0.0F)')
    if nome == 'ScWidgets.java':
        f = f.replace('var0x -> var0x.name.toLowerCase', 'var0x -> ((dev.sober.module.Module)var0x).name.toLowerCase')
    if nome == 'ClientWidgets.java' and '(List<?>)ScHudInput' not in f:
        f = f.replace('widgets = ScHudInput.soundsOnly(', 'widgets = (List<ClientWidgets.Widget>)(List<?>)ScHudInput.soundsOnly(')
    if nome == 'KeyboardInputMixin.java':
        f = f.replace('this.field_55868 = Vec2f.ZERO;',
                      '((net.minecraft.client.input.Input)(Object)this).movementForward = 0.0F;\n'
                      '      ((net.minecraft.client.input.Input)(Object)this).movementSideways = 0.0F;')

    if f != original:
        arq.write_text(f, encoding='utf-8')
