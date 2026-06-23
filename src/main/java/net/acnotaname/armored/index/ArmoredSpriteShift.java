package net.acnotaname.armored.index;

import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.connected_textures.CBCCTSpriteShifter;
import rbasamoyai.createbigcannons.index.CBCCTTypes;

public class ArmoredSpriteShift
{
    public static final CTSpriteShiftEntry STEEL_LASER_BARREL = cannon("cannon_barrel/steel_laser_cannon_barrel");
    public static final CTSpriteShiftEntry BUILT_UP_STEEL_LASER_BARREL = cannon("cannon_barrel/built_up_steel_laser_cannon_barrel");
    public static final CTSpriteShiftEntry STEEL_LASER_CHAMBER = cannon("cannon_chamber/steel_laser_cannon_chamber");
    public static final CTSpriteShiftEntry BUILT_UP_STEEL_LASER_CHAMBER = cannon("cannon_chamber/built_up_steel_laser_cannon_chamber", 2);
    public static final CTSpriteShiftEntry THICK_STEEL_LASER_CHAMBER = cannon("cannon_chamber/thick_steel_laser_cannon_chamber", 2);
    public static final CTSpriteShiftEntry NETHERSTEEL_LASER_BARREL = cannon("cannon_barrel/nethersteel_laser_cannon_barrel");
    public static final CTSpriteShiftEntry BUILT_UP_NETHERSTEEL_LASER_BARREL = cannon("cannon_barrel/built_up_nethersteel_laser_cannon_barrel");
    public static final CTSpriteShiftEntry NETHERSTEEL_LASER_CHAMBER = cannon("cannon_chamber/nethersteel_laser_cannon_chamber");
    public static final CTSpriteShiftEntry BUILT_UP_NETHERSTEEL_LASER_CHAMBER = cannon("cannon_chamber/built_up_nethersteel_laser_cannon_chamber", 2);
    public static final CTSpriteShiftEntry THICK_NETHERSTEEL_LASER_CHAMBER = cannon("cannon_chamber/thick_nethersteel_laser_cannon_chamber", 2);
    public static final CTSpriteShiftEntry STEEL_LASER_SLIDING_BREECH_SIDE = slidingBreech("steel_laser_sliding_breech_side");
    public static final CTSpriteShiftEntry STEEL_LASER_SLIDING_BREECH_SIDE_HOLE = slidingBreech("steel_laser_sliding_breech_side_hole");

    public static CTSpriteShiftEntry cannon(String name)
    {
        return cannon(name, 1);
    }

    public static CTSpriteShiftEntry cannon(String name, int spriteScale)
    {
        return CBCCTSpriteShifter.getCT(CBCCTTypes.CANNON, spriteScale, CreateBigCannons.resource("block/" + name + "_side"), CreateBigCannons.resource("block/" + name + "_side_connected"));
    }

    public static CTSpriteShiftEntry slidingBreech(String name)
    {
        return CBCCTSpriteShifter.getCT(AllCTTypes.VERTICAL, 1, CreateBigCannons.resource("block/sliding_breech/" + name), CreateBigCannons.resource("block/sliding_breech/" + name + "_connected"));
    }
}
