package com.example.eyefungemini.data.hardware

/**
 * 棱镜映射表使用示例
 * 演示如何使用 PrismMapping 来查找转盘位置
 */

object PrismMappingExample {
    
    /**
     * 示例1: 查找BI3的转盘位置
     */
    fun exampleFindBI3() {
        val positions = PrismMapping.findBIPositions(3f)
        println("BI3 的位置:")
        positions.forEach { pos ->
            println("  组: ${pos.group}, 转盘: ${pos.number}, 槽位: ${pos.slot}")
        }
        // 预期输出: 右组 p2, 槽位 3
    }
    
    /**
     * 示例2: 查找BO12的转盘位置
     */
    fun exampleFindBO12() {
        val positions = PrismMapping.findBOPositions(12f)
        println("BO12 的位置:")
        positions.forEach { pos ->
            println("  组: ${pos.group}, 转盘: ${pos.number}, 槽位: ${pos.slot}")
        }
        // 预期输出: 左组 p3, 槽位 2; 右组 p3, 槽位 9
    }
    
    /**
     * 示例3: 查找+25度镜片的位置
     */
    fun exampleFindLensPower25() {
        val positions = PrismMapping.findLensPowerPositions(25f)
        println("+25度镜片的位置:")
        positions.forEach { pos ->
            println("  组: ${pos.group}, 转盘: ${pos.number}, 槽位: ${pos.slot}")
        }
        // 预期输出: 左组 p1, 槽位 0; 右组 p1, 槽位 11
    }
    
    /**
     * 示例4: 查找黑片的位置
     */
    fun exampleFindBlackFilter() {
        val positions = PrismMapping.findSpecialPrismPositions(PrismType.BlackFilter)
        println("黑片的位置:")
        positions.forEach { pos ->
            println("  组: ${pos.group}, 转盘: ${pos.number}, 槽位: ${pos.slot}")
        }
        // 预期输出: 左组 p2, 槽位 0; 右组 p2, 槽位 11
    }
    
    /**
     * 示例5: 根据转盘位置获取棱镜类型
     */
    fun exampleGetPrismType() {
        val position = TurretPosition(TurretGroup.LEFT, TurretNumber.P3, 0)
        val prismType = PrismMapping.getPrismType(position)
        println("左组 p3 槽位 0 的棱镜类型: $prismType")
        // 预期输出: BO(value=8.0)
    }
    
    /**
     * 示例6: 查找组合位置（BI + BO + 镜片度数）
     */
    fun exampleFindOptimalPositions() {
        val positions = PrismMapping.findOptimalPositions(
            biValue = 3f,
            boValue = 4f,
            lensPower = 25f
        )
        println("BI3 + BO4 + +25度的位置组合:")
        positions.forEach { pos ->
            val prismType = PrismMapping.getPrismType(pos)
            println("  组: ${pos.group}, 转盘: ${pos.number}, 槽位: ${pos.slot}, 类型: $prismType")
        }
    }
    
    /**
     * 示例7: 获取所有转盘槽位信息
     */
    fun exampleGetAllSlots() {
        val allSlots = PrismMapping.getAllPrismSlots()
        println("所有转盘槽位总数: ${allSlots.size}")
        
        // 统计各类型棱镜数量
        val biCount = allSlots.count { it.prismType is PrismType.BI }
        val boCount = allSlots.count { it.prismType is PrismType.BO }
        val lensCount = allSlots.count { it.prismType is PrismType.LensPower }
        val emptyCount = allSlots.count { it.prismType is PrismType.Empty }
        
        println("BI棱镜数量: $biCount")
        println("BO棱镜数量: $boCount")
        println("镜片度数数量: $lensCount")
        println("空槽位数量: $emptyCount")
    }
}

