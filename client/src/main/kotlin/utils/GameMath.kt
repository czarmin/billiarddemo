package utils

import vision.gears.webglmath.Vec2
import kotlin.math.abs

class GameMath {
    companion object {
        fun intersects(pos1: Vec2, size1: Vec2, pos2: Vec2, size2: Vec2): Boolean {
            val tL1 = pos1 + Vec2(size1.x/2f,size1.y/2f);
            val tL2 = pos2 + Vec2(size2.x/2f,size2.y/2f);

            return  tL1.x < tL2.x + size2.x &&
                    tL1.x + size1.x > tL2.x &&
                    tL1.y < tL2.y + size2.y &&
                    tL1.y + size1.y > tL2.y

        }

        fun directedCollide(pos1: Vec2, size1: Vec2, pos2: Vec2, size2: Vec2): Vec2 {
            val half1 = size1 * 0.5f
            val half2 = size2 * 0.5f
            val delta = pos2 - pos1

            val intersect = Vec2(
                abs(delta.x) - (half1.x + half2.x),
                abs(delta.y) - (half1.y + half2.y)
            )

            // If both overlaps are negative, there is a collision
            if (intersect.x < 0 && intersect.y < 0) {
                return if (intersect.x > intersect.y) {
                    // Collision is more on the X axis
                    if (delta.x > 0) Vec2(-1f, 0f) else Vec2(1f, 0f)
                } else {
                    // Collision is more on the Y axis
                    if (delta.y > 0) Vec2(0f, -1f) else Vec2(0f, 1f)
                }
            }

            // No collision
            return Vec2(0f, 0f)
        }
    }
}