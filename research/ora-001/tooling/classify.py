"""Multi-label catalog: evidence is a declared name/type or direct bytecode reference."""
import re
SYSTEMS = [
    ("01","初始化与注册",r"GameRegistry|FML(?:Pre|Post)?InitializationEvent|CustomRegister|CreativeTabs|ClientRegistry"),
    ("02","方块与 metadata",r"/blocks/|/Block[A-Z]|getBlockMetadata|setBlockMetadata|damageDropped|getSubBlocks"),
    ("03","流体",r"/liquids/|forge/fluids/|BlockFluid|Bucket"),
    ("04","形状、碰撞与硬底",r"AxisAlignedBB|CollisionBoundingBox|setBlockBounds|getSelectedBoundingBox|isSideSolid"),
    ("05","下沉与实体运动",r"motion[XYZ]|moveEntity|onEntityCollidedWithBlock|setVelocity|fallDistance"),
    ("06","移动限制与受困",r"PotionStuck|CustomPotionEvent|CustomVarPlayer|jumpMovementFactor|setInWeb"),
    ("07","氧气及伤害",r"AirEvent|DamageSource|attackEntityFrom|decreaseAirSupply|getAir\b|setAir\b"),
    ("08","污渍及清洗",r"MuddyEvent|MudModelRenderer|CustomRenderPlayerEvent|MudLevel|mudType|mudLevel"),
    ("09","摄像机与遮挡",r"Overlay|InsideOfMaterial|OpaqueCube|Viewpoint|Camera"),
    ("10","特殊渲染与模型",r"/client/renderer|/Render[A-Z]|/Model[A-Z]|org/lwjgl/opengl"),
    ("11","粒子、气泡与音效",r"EntityBubble|spawnParticle|playSound|SoundType|EffectRenderer"),
    ("12","方块更新与传播",r"updateTick|onNeighborBlockChange|scheduleBlockUpdate|Breaking|randomDisplayTick"),
    ("13","物品、装备及合成",r"/items/|/item/|IRecipe|addRecipe|addShapelessRecipe|ItemStack"),
    ("14","生物、实体及 AI",r"/entity/(passive|monster|ai)/|/entity/Entity(?:Bee|TarSlime|VoreSlime|Fish|Tentacles)"),
    ("15","方块实体",r"TileEntity|tileentity/|Tileentity/"),
    ("16","世界生成和结构",r"WorldGen|GenerateDesert|GenerateMucus|IChunkProvider|PopulateChunkEvent"),
    ("17","保存与 NBT",r"NBTTag|NBTBase|/nbt/|saveNBTData|loadNBTData|WorldSavedData"),
    ("18","网络",r"simpleimpl|/network/|io/netty|(?:Rope|Rescue|Hook)Message"),
    ("19","配置",r"forge/common/config/|/Configuration|FMLPreInitializationEvent#getModConfigurationDirectory"),
    ("20","外部模组兼容",r"biomesoplenty|thebetweenlands|twilightforest|nevermine|atum/|erebus/|isModLoaded|AoA.cfg|BiomesOPlenty"),
    ("21","其他或待归类",None)]
PATTERNS=[(k,re.compile(p,re.I)) for k,_,p in SYSTEMS if p]
def dependency(owner):
    if owner.startswith("MoreFunQuicksandMod/"):return "MFQM"
    if owner.startswith("net/minecraft/"):return "Minecraft 1.7.10"
    if owner.startswith(("cpw/mods/fml/","net/minecraftforge/")):return "Forge/FML 10.13.4.1614 (tested)"
    if owner.startswith(("java/","javax/")):return "Java"
    if owner.startswith("["):return "JVM array"
    return owner.split("/")[0]+"/"+(owner.split("/")+[""])[1]

def access(owner,name,alias,opcode,kind):
    if not (owner.startswith("net/minecraft/"+kind+"/") or (kind=="entity" and owner.startswith("MoreFunQuicksandMod/main/entity/"))):return ""
    if opcode.startswith("get"):return "READ_FIELD"
    if opcode.startswith("put"):return "WRITE_FIELD"
    if alias.startswith(("get","is","can","has","check")):return "READ_CANDIDATE"
    if alias.startswith(("set","remove","spawn","schedule","attack","add","move","update","mark")):return "WRITE_CANDIDATE"
    return "CALL_EFFECT_UNKNOWN"
