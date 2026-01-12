package com.example.eyefungemini.data.hardware

/**
 * 棱镜映射表
 * 将度数、BI值/BO值映射到转盘位置
 * 
 * 转盘结构：
 * - 6个转盘：左（l）右（r）两组，每组3个转盘
 * - 转盘编号：左组 p3, p2, p1；右组 p1, p2, p3
 * - 每个转盘有12个棱镜孔（位置0-11）
 */

/**
 * 转盘组（左/右）
 */
enum class TurretGroup {
    LEFT,   // 左组
    RIGHT   // 右组
}

/**
 * 转盘编号（p1, p2, p3）
 */
enum class TurretNumber {
    P1,
    P2,
    P3
}

/**
 * 转盘位置标识
 */
data class TurretPosition(
    val group: TurretGroup,      // 左组或右组
    val number: TurretNumber,    // p1, p2, p3
    val slot: Int                // 槽位编号 0-11
) {
    init {
        require(slot in 0..11) { "槽位编号必须在0-11之间" }
    }
}

/**
 * 棱镜类型
 */
sealed class PrismType {
    data class BI(val value: Float) : PrismType()      // Base In 棱镜，如 BI3, BI4, BI6, BI8, BI12
    data class BO(val value: Float) : PrismType()     // Base Out 棱镜，如 BO3, BO4, BO5, BO6, BO7, BO8, BO10, BO12
    data class LensPower(val power: Float) : PrismType()  // 镜片度数，如 +25, -25, +50, -50 等
    object BlackFilter : PrismType()                  // 黑片
    object RedFilter : PrismType()                     // 红滤光片
    object GreenFilter : PrismType()                   // 绿滤光片
    object CrossCylinder : PrismType()                // 交叉圆柱镜
    object HorizontalMaddox : PrismType()             // 水平马氏杆
    object Empty : PrismType()                         // 空槽位
}

/**
 * 棱镜槽位信息
 */
data class PrismSlot(
    val position: TurretPosition,  // 转盘位置
    val prismType: PrismType       // 棱镜类型
)

/**
 * 棱镜映射表
 * 根据用户提供的转盘数据构建映射关系
 */
object PrismMapping {
    
    /**
     * 转盘数据表
     * 按照用户提供的数据结构组织
     */
    private val turretData: Map<TurretGroup, Map<TurretNumber, List<PrismType>>> = mapOf(
        // 左组
        TurretGroup.LEFT to mapOf(
            // 左组 p3
            TurretNumber.P3 to listOf(
                PrismType.BO(8f),      // 0: b08
                PrismType.BO(10f),     // 1: bo10
                PrismType.BO(12f),     // 2: bo12
                PrismType.Empty,       // 3: 空
                PrismType.BI(6f),      // 4: bi6
                PrismType.BI(8f),      // 5: bi8
                PrismType.BI(12f),     // 6: bi12
                PrismType.BO(3f),      // 7: bo3
                PrismType.BO(4f),      // 8: bo4
                PrismType.BO(5f),      // 9: bo5
                PrismType.BO(6f),      // 10: bo6
                PrismType.BO(7f)       // 11: bo7
            ),
            // 左组 p2
            TurretNumber.P2 to listOf(
                PrismType.BlackFilter,         // 0: 黑片
                PrismType.LensPower(300f),     // 1: +300
                PrismType.Empty,               // 2: 空
                PrismType.LensPower(-300f),    // 3: -300
                PrismType.LensPower(-600f),    // 4: -600
                PrismType.LensPower(-900f),    // 5: -900
                PrismType.LensPower(-1200f),   // 6: -1200
                PrismType.BI(4f),             // 7: bi4
                PrismType.BI(3f),             // 8: bi3
                PrismType.Empty,               // 9: 空
                PrismType.CrossCylinder,       // 10: 交叉圆柱镜
                PrismType.GreenFilter          // 11: 绿
            ),
            // 左组 p1
            TurretNumber.P1 to listOf(
                PrismType.LensPower(25f),       // 0: +25
                PrismType.Empty,               // 1: 空
                PrismType.LensPower(-25f),     // 2: -25
                PrismType.LensPower(-50f),     // 3: -50
                PrismType.LensPower(-75f),     // 4: -75
                PrismType.LensPower(-100f),    // 5: -100
                PrismType.LensPower(175f),     // 6: +175
                PrismType.LensPower(150f),     // 7: +150
                PrismType.LensPower(125f),     // 8: +125
                PrismType.LensPower(100f),     // 9: +100
                PrismType.LensPower(75f),      // 10: +75
                PrismType.LensPower(50f)       // 11: +50
            )
        ),
        // 右组
        TurretGroup.RIGHT to mapOf(
            // 右组 p1
            TurretNumber.P1 to listOf(
                PrismType.LensPower(50f),       // 0: +50
                PrismType.LensPower(75f),       // 1: +75
                PrismType.LensPower(100f),      // 2: +100
                PrismType.LensPower(125f),      // 3: +125
                PrismType.LensPower(150f),      // 4: +150
                PrismType.LensPower(175f),      // 5: +175
                PrismType.LensPower(-100f),     // 6: -100
                PrismType.LensPower(-75f),      // 7: -75
                PrismType.LensPower(-50f),      // 8: -50
                PrismType.LensPower(-25f),      // 9: -25
                PrismType.Empty,               // 10: 空
                PrismType.LensPower(25f)        // 11: +25
            ),
            // 右组 p2
            TurretNumber.P2 to listOf(
                PrismType.RedFilter,           // 0: 红滤光片
                PrismType.CrossCylinder,       // 1: 交叉圆柱镜
                PrismType.HorizontalMaddox,    // 2: 水平马氏杆
                PrismType.BI(3f),              // 3: bi3
                PrismType.BI(4f),              // 4: bi4
                PrismType.LensPower(-1200f),   // 5: -1200
                PrismType.LensPower(-900f),    // 6: -900
                PrismType.LensPower(-600f),    // 7: -600
                PrismType.LensPower(-300f),    // 8: -300
                PrismType.Empty,               // 9: 空
                PrismType.LensPower(300f),     // 10: +300
                PrismType.BlackFilter          // 11: 黑
            ),
            // 右组 p3
            TurretNumber.P3 to listOf(
                PrismType.BO(7f),              // 0: bo7
                PrismType.BO(6f),              // 1: b06
                PrismType.BO(5f),              // 2: bo5
                PrismType.BO(4f),              // 3: bo4
                PrismType.BO(3f),              // 4: bo3
                PrismType.BI(12f),             // 5: bi12
                PrismType.BI(8f),              // 6: bi8
                PrismType.BI(6f),              // 7: bi6
                PrismType.Empty,               // 8: 空
                PrismType.BO(12f),             // 9: bo12
                PrismType.BO(10f),             // 10: bo10
                PrismType.BO(8f)               // 11: bo8
            )
        )
    )
    
    /**
     * 根据转盘位置获取棱镜类型
     */
    fun getPrismType(position: TurretPosition): PrismType? {
        return turretData[position.group]
            ?.get(position.number)
            ?.getOrNull(position.slot)
    }
    
    /**
     * 根据BI值查找转盘位置
     * @param biValue BI值（如 3, 4, 6, 8, 12）
     * @return 转盘位置列表（可能有多个位置包含相同的BI值）
     */
    fun findBIPositions(biValue: Float): List<TurretPosition> {
        val positions = mutableListOf<TurretPosition>()
        
        turretData.forEach { (group, turrets) ->
            turrets.forEach { (number, slots) ->
                slots.forEachIndexed { index, prismType ->
                    if (prismType is PrismType.BI && prismType.value == biValue) {
                        positions.add(TurretPosition(group, number, index))
                    }
                }
            }
        }
        
        return positions
    }
    
    /**
     * 根据BO值查找转盘位置
     * @param boValue BO值（如 3, 4, 5, 6, 7, 8, 10, 12）
     * @return 转盘位置列表（可能有多个位置包含相同的BO值）
     */
    fun findBOPositions(boValue: Float): List<TurretPosition> {
        val positions = mutableListOf<TurretPosition>()
        
        turretData.forEach { (group, turrets) ->
            turrets.forEach { (number, slots) ->
                slots.forEachIndexed { index, prismType ->
                    if (prismType is PrismType.BO && prismType.value == boValue) {
                        positions.add(TurretPosition(group, number, index))
                    }
                }
            }
        }
        
        return positions
    }
    
    /**
     * 根据镜片度数查找转盘位置
     * @param power 镜片度数（如 +25, -25, +50, -50 等）
     * @return 转盘位置列表（可能有多个位置包含相同的度数）
     */
    fun findLensPowerPositions(power: Float): List<TurretPosition> {
        val positions = mutableListOf<TurretPosition>()
        
        turretData.forEach { (group, turrets) ->
            turrets.forEach { (number, slots) ->
                slots.forEachIndexed { index, prismType ->
                    if (prismType is PrismType.LensPower && prismType.power == power) {
                        positions.add(TurretPosition(group, number, index))
                    }
                }
            }
        }
        
        return positions
    }
    
    /**
     * 查找特殊棱镜的位置
     * @param specialType 特殊类型（黑片、红滤光片、绿滤光片、交叉圆柱镜、水平马氏杆）
     * @return 转盘位置列表
     */
    fun findSpecialPrismPositions(specialType: PrismType): List<TurretPosition> {
        val positions = mutableListOf<TurretPosition>()
        
        turretData.forEach { (group, turrets) ->
            turrets.forEach { (number, slots) ->
                slots.forEachIndexed { index, prismType ->
                    if (prismType::class == specialType::class && prismType == specialType) {
                        positions.add(TurretPosition(group, number, index))
                    }
                }
            }
        }
        
        return positions
    }
    
    /**
     * 获取所有转盘位置和对应的棱镜类型
     * @return 所有棱镜槽位信息
     */
    fun getAllPrismSlots(): List<PrismSlot> {
        val slots = mutableListOf<PrismSlot>()
        
        turretData.forEach { (group, turrets) ->
            turrets.forEach { (number, prismTypes) ->
                prismTypes.forEachIndexed { index, prismType ->
                    val position = TurretPosition(group, number, index)
                    slots.add(PrismSlot(position, prismType))
                }
            }
        }
        
        return slots
    }
    
    /**
     * 根据BI/BO值和镜片度数查找最佳转盘位置组合
     * 优先选择同一转盘组内的位置，减少转盘切换
     * 
     * @param biValue BI值（可选）
     * @param boValue BO值（可选）
     * @param lensPower 镜片度数（可选）
     * @return 转盘位置组合，如果找不到则返回空列表
     */
    fun findOptimalPositions(
        biValue: Float? = null,
        boValue: Float? = null,
        lensPower: Float? = null
    ): List<TurretPosition> {
        val positions = mutableListOf<TurretPosition>()
        
        // 查找BI位置
        biValue?.let { positions.addAll(findBIPositions(it)) }
        
        // 查找BO位置
        boValue?.let { positions.addAll(findBOPositions(it)) }
        
        // 查找镜片度数位置
        lensPower?.let { positions.addAll(findLensPowerPositions(it)) }
        
        // TODO: 可以添加优化逻辑，选择同一转盘组内的位置组合
        // 目前返回所有找到的位置
        
        return positions
    }
}

