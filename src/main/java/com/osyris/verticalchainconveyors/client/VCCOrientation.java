package com.osyris.verticalchainconveyors.client;

import org.joml.Quaternionf;

import com.mojang.math.Axis;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/** How the parts drawn on top of the block model are turned to match the mounting face. */
public final class VCCOrientation {
    private VCCOrientation() {}

    /** Turns the upright shaft model, which belongs to a floor conveyor, to point away from the mount. */
    public static Quaternionf shaft(Direction facing) {
        Direction out = facing.getOpposite();
        return new Quaternionf().rotationTo(0, 1, 0, out.getStepX(), out.getStepY(), out.getStepZ());
    }

    /** Turns a chain guide so it points along the connection in the wheel plane. */
    public static Quaternionf guard(Direction facing, BlockPos connection) {
        Quaternionf rotation = new Quaternionf();
        Direction.Axis axis = facing.getAxis();
        if (axis == Direction.Axis.X) {
            float yaw = Mth.RAD_TO_DEG * (float) Mth.atan2(connection.getZ(), connection.getY());
            rotation.mul(Axis.XP.rotationDegrees(yaw - 90));
            rotation.mul(Axis.ZP.rotationDegrees(facing == Direction.WEST ? -90 : 90));
        } else if (axis == Direction.Axis.Z) {
            float yaw = Mth.RAD_TO_DEG * (float) Mth.atan2(connection.getY(), connection.getX());
            rotation.mul(Axis.ZP.rotationDegrees(yaw - 90));
            rotation.mul(Axis.XP.rotationDegrees(-90));
            if (facing == Direction.NORTH)
                rotation.mul(Axis.ZP.rotationDegrees(180));
        } else {
            float yaw = Mth.RAD_TO_DEG * (float) Mth.atan2(connection.getX(), connection.getZ());
            rotation.mul(Axis.YP.rotationDegrees(yaw));
            rotation.mul(Axis.ZP.rotationDegrees(180));
        }
        return rotation;
    }
}
