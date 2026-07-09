package com.example.data

object ProductCatalog {
    val products = listOf(
        // Category: 手机 (Smartphones)
        Product(
            id = "phone_01",
            name = "华为 Mate 60 Pro 12GB+512GB 雅川青",
            category = "手机",
            price = 6999.0,
            originalPrice = 7999.0,
            brand = "华为 (Huawei)",
            model = "Mate 60 Pro",
            description = "搭载超光变XMAGE影像，全新双向卫星通话功能，第二代昆仑玻璃，高频PWM调光，超强5000mAh大电池与88W超级快充，自研麒麟芯片强劲动力，鸿蒙系统提供无缝的多端联动与企业级安全保护。",
            specs = mapOf(
                "处理器" to "麒麟 9000s 8核",
                "运行内存" to "12GB LPDDR5X",
                "存储空间" to "512GB UFS 4.0",
                "屏幕规格" to "6.82英寸 OLED 1.5K 120Hz LTPO",
                "后置相机" to "5000万像素超光变镜头+1200万超广角+4800万超微距长焦",
                "前置相机" to "1300万像素超广角+3D深感摄像头",
                "电池容量" to "5000mAh (支持88W有线+50W无线)",
                "操作系统" to "HarmonyOS 4.0"
            ),
            stock = 120,
            image = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&q=80&w=600",
            rating = 4.9f,
            reviewCount = 1250,
            reviews = listOf(
                ProductReview("张**先生", 5, "通话非常清晰，特别是卫星通话功能在野外露营太有安全感了。做工非常精致！", "2026-06-15", likes = 45),
                ProductReview("李*华", 4, "系统流畅，麒麟回归令人振奋，雅川青颜色真好看，握持手感极佳。", "2026-06-20", likes = 12)
            )
        ),
        Product(
            id = "phone_02",
            name = "小米 14 Ultra 16GB+512GB 黑色 徕卡光学",
            category = "手机",
            price = 6499.0,
            originalPrice = 6999.0,
            brand = "小米 (Xiaomi)",
            model = "14 Ultra",
            description = "专业影像旗舰！搭载徕卡全明星四摄，一英寸可变光圈主摄，骁龙8 Gen3处理器，全新双向卫星通信，5300mAh金沙江电池，带来极致的移动摄影和性能怪兽体验。",
            specs = mapOf(
                "处理器" to "高通骁龙 8 Gen 3",
                "运行内存" to "16GB LPDDR5X",
                "存储空间" to "512GB UFS 4.0",
                "屏幕规格" to "6.73英寸 2K OLED 120Hz LTPO 3000nit",
                "后置相机" to "5000万徕卡主摄(LYT-900 1英寸)+5000万超广角+5000万长焦+5000万超长焦",
                "电池容量" to "5300mAh (支持90W有线+80W无线)",
                "散热系统" to "环形冷泵散热系统"
            ),
            stock = 85,
            image = "https://images.unsplash.com/photo-1598327105666-5b89351aff97?auto=format&fit=crop&q=80&w=600",
            rating = 4.8f,
            reviewCount = 980,
            reviews = listOf(
                ProductReview("数码极客", 5, "徕卡影调太毒了，拍照质感无敌，一英寸主摄夜景纯净度拉满！性能释放非常平稳。", "2026-05-10", likes = 88)
            )
        ),

        // Category: 笔记本电脑 (Laptops)
        Product(
            id = "laptop_01",
            name = "联想 拯救者 Y9000P 16英寸高端游戏笔记本电脑",
            category = "笔记本电脑",
            price = 9999.0,
            originalPrice = 11999.0,
            brand = "联想 (Lenovo)",
            model = "Legion Y9000P",
            description = "电竞玩家挚爱！搭载第14代英特尔酷睿i9处理器与RTX 4060高性能独显，240Hz超高刷专业电竞屏，霜刃Pro散热系统，带来强悍的游戏及内容创作渲染能力。",
            specs = mapOf(
                "处理器" to "Intel Core i9-14900HX (24核心/32线程)",
                "显卡" to "NVIDIA GeForce RTX 4060 Laptop (8GB 140W满功耗)",
                "内存" to "16GB DDR5 5600MHz (双通道)",
                "硬盘" to "1TB PCIe 4.0 NVMe SSD",
                "屏幕" to "16英寸 2.5K (2560x1600) IPS 240Hz 500nits HDR400",
                "散热" to "双风扇+五热管+全铜霜刃Pro系统"
            ),
            stock = 45,
            image = "https://images.unsplash.com/photo-1603302576837-37561b2e2302?auto=format&fit=crop&q=80&w=600",
            rating = 4.7f,
            reviewCount = 340,
            reviews = listOf(
                ProductReview("电竞小子", 5, "吃鸡、黑神话大作满特效无压力，风扇狂飙时确实有点声音，但散热非常给力，帧率稳成狗！", "2026-07-02", likes = 29)
            )
        ),
        Product(
            id = "laptop_02",
            name = "Apple MacBook Pro 16英寸 (M3 Max/48G/1T)",
            category = "笔记本电脑",
            price = 27999.0,
            originalPrice = 29999.0,
            brand = "Apple",
            model = "MacBook Pro 16 M3 Max",
            description = "终极创作者移动工作站。M3 Max芯片带给你极致的编译、视频剪辑、3D渲染和AI大模型本地部署能力，超长22小时续航，Liquid Retina XDR极致音画体验。",
            specs = mapOf(
                "处理器" to "Apple M3 Max (16核CPU / 40核GPU)",
                "统一内存" to "48GB 高带宽统一内存",
                "存储空间" to "1TB 超高速固态硬盘",
                "显示屏" to "16.2英寸 Liquid Retina XDR (3024x1964) 120Hz ProMotion",
                "续航" to "最长22小时视频播放",
                "接口" to "雷雳4 x3, HDMI, SDXC插槽, MagSafe 3"
            ),
            stock = 15,
            image = "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?auto=format&fit=crop&q=80&w=600",
            rating = 4.9f,
            reviewCount = 120,
            reviews = listOf(
                ProductReview("iOS开发者", 5, "编译大型Swift项目比以前快了一倍，48G大内存在跑本地小模型时十分舒适，屏幕非常震撼。", "2026-04-25", likes = 54)
            )
        ),

        // Category: 台式电脑 (Desktop PCs)
        Product(
            id = "desktop_01",
            name = "联想 刃9000K 旗舰水冷电竞台式电脑整机",
            category = "台式电脑",
            price = 19999.0,
            originalPrice = 22999.0,
            brand = "联想 (Lenovo)",
            model = "刃 9000K",
            description = "专为发烧级玩家和专业图形工作站打造。搭载i9旗舰处理器、RTX 4080 Super独显与高规格全景侧透360水冷散热机箱，轻松碾压主流3D大作与高负载工作。",
            specs = mapOf(
                "处理器" to "Intel Core i9-14900KF",
                "显卡" to "NVIDIA GeForce RTX 4080 Super 16GB",
                "内存" to "32GB DDR5 6400MHz RGB",
                "硬盘" to "2TB PCIe 4.0 NVMe SSD",
                "主板" to "Z790 高规格电竞主板",
                "散热" to "360分区全景一体式水冷散热",
                "电源" to "1000W 80Plus金牌全模组"
            ),
            stock = 20,
            image = "https://images.unsplash.com/photo-1587831990711-23ca6441447b?auto=format&fit=crop&q=80&w=600",
            rating = 4.8f,
            reviewCount = 75,
            reviews = listOf(
                ProductReview("硬核DIY", 5, "省去了自己装机的繁琐，联想全国上门联保让人安心。跑分直接起飞，RTX 4080S通杀所有4K游戏！", "2026-06-29", likes = 18)
            )
        ),

        // Category: DIY 电脑配件 - CPU
        Product(
            id = "cpu_01",
            name = "AMD 锐龙 9 7950X 处理器 (16核32线程/5.7GHz)",
            category = "CPU",
            price = 3399.0,
            originalPrice = 3999.0,
            brand = "AMD",
            model = "Ryzen 9 7950X",
            description = "AMD AM5 平台旗舰级神U。5nm先进制程，16核32线程的恐怖规格，单核加速频率高达5.7GHz。完美契合大规模渲染、多线程计算和骨灰级游戏平台需求。",
            specs = mapOf(
                "核心/线程" to "16核心/32线程",
                "基础频率" to "4.5GHz",
                "加速频率" to "最高5.7GHz",
                "三级缓存" to "64MB",
                "热设计功耗(TDP)" to "170W",
                "接口插槽" to "Socket AM5",
                "集成显卡" to "AMD Radeon Graphics"
            ),
            stock = 150,
            image = "https://images.unsplash.com/photo-1591405351990-4726e331f141?auto=format&fit=crop&q=80&w=600",
            rating = 4.9f,
            reviewCount = 450,
            reviews = listOf(
                ProductReview("硅谷打工人", 5, "多线程生产力神器，渲染视频、跑神经网络数据极其平滑，性价比很高。", "2026-06-01", likes = 32)
            )
        ),

        // Category: DIY 电脑配件 - 显卡 (GPU)
        Product(
            id = "gpu_01",
            name = "华硕 ROG STRIX RTX 4090 O24G 猛禽显卡",
            category = "显卡",
            price = 15999.0,
            originalPrice = 17999.0,
            brand = "华硕 (ASUS)",
            model = "ROG STRIX RTX 4090",
            description = "卡皇降临！华硕猛禽系列旗舰显卡，全新Ada Lovelace架构，支持DLSS 3.0与第四代Tensor Core。3.5槽超厚散热，顶级供电，出厂超频，光线追踪极致呈现。",
            specs = mapOf(
                "核心代号" to "AD102-300",
                "CUDA核心数" to "16384个",
                "显存容量" to "24GB GDDR6X",
                "显存位宽" to "384bit",
                "核心加速频率" to "2610MHz (OC Mode: 2640MHz)",
                "输出接口" to "HDMI 2.1a x2, DisplayPort 1.4a x3",
                "建议电源" to "1000W 及以上"
            ),
            stock = 10,
            image = "https://images.unsplash.com/photo-1591488320449-011701bb6704?auto=format&fit=crop&q=80&w=600",
            rating = 4.9f,
            reviewCount = 210,
            reviews = listOf(
                ProductReview("ROG死忠粉", 5, "败家之眼无悔的选择！不仅是打游戏，跑本地DeepSeek、Stable Diffusion直接秒速生成，24G显存爽翻。", "2026-06-18", likes = 99)
            )
        ),

        // Category: DIY 电脑配件 - 主板
        Product(
            id = "motherboard_01",
            name = "华硕 ROG MAXIMUS Z790 HERO 主板",
            category = "主板",
            price = 4599.0,
            originalPrice = 4999.0,
            brand = "华硕 (ASUS)",
            model = "ROG MAXIMUS Z790 HERO",
            description = "Intel 13/14代酷睿黄金座驾。20+1供电模组，支持DDR5内存超频，配备双雷电4接口、PCIe 5.0插槽以及大面积阳极氧化金属散热装甲，至臻超频实力，释放平台全部性能极限。",
            specs = mapOf(
                "芯片组" to "Intel Z790",
                "主板架构" to "ATX (大板)",
                "支持CPU" to "第14/13/12代 Intel Core (LGA1700)",
                "内存插槽" to "4 x DDR5 DIMM (最高192GB / 7800+MHz OC)",
                "扩展插槽" to "2 x PCIe 5.0 x16, 1 x PCIe 4.0 x16",
                "存储接口" to "5 x M.2 接口, 6 x SATA 6Gb/s",
                "网络" to "Intel 2.5G网卡 + Wi-Fi 6E"
            ),
            stock = 30,
            image = "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&q=80&w=600",
            rating = 4.8f,
            reviewCount = 115,
            reviews = listOf(
                ProductReview("极限超频", 5, "BIOS选项极其丰富，供电稳如泰山。带着i9超到6.0G十分轻松。败家之眼信仰满分！", "2026-05-18", likes = 14)
            )
        ),

        // Category: DIY 电脑配件 - 内存
        Product(
            id = "ram_01",
            name = "美商海盗船 复仇者 DDR5 6000 32G(16Gx2) 套装",
            category = "内存",
            price = 899.0,
            originalPrice = 1099.0,
            brand = "美商海盗船 (Corsair)",
            model = "Vengeance DDR5 32GB",
            description = "专为新一代高性能平台优化。精选优质颗粒，支持Intel XMP 3.0，铝合金精美散热片，超频能力强，极速传输延迟更低，多任务处理毫无卡顿，流畅高效。",
            specs = mapOf(
                "内存容量" to "32GB (16GB x 2 双通道)",
                "内存类型" to "DDR5",
                "工作频率" to "6000MHz",
                "时序 (CL)" to "CL36",
                "工作电压" to "1.35V",
                "散热片" to "高性能阳极氧化铝散热片",
                "特色功能" to "支持 XMP 3.0"
            ),
            stock = 300,
            image = "https://images.unsplash.com/photo-1541029071515-84cc54f84dc5?auto=format&fit=crop&q=80&w=600",
            rating = 4.8f,
            reviewCount = 670,
            reviews = listOf(
                ProductReview("酷玩PC", 5, "默频下直接开启XMP上到6000，稳得不行，海盗船牌子很靠谱。", "2026-05-02", likes = 8)
            )
        ),

        // Category: DIY 电脑配件 - 固态硬盘
        Product(
            id = "ssd_01",
            name = "三星 990 PRO 2TB NVMe M.2 固态硬盘",
            category = "固态硬盘（SSD）",
            price = 1199.0,
            originalPrice = 1399.0,
            brand = "三星 (Samsung)",
            model = "990 PRO 2TB",
            description = "PCIe 4.0 速度巅峰！读取速度高达7450MB/s，搭载三星自研Pascal主控与智能温控机制，提供极佳的能效比与极低的发热，大型游戏、设计软件加载秒开，提供惊人的存储表现。",
            specs = mapOf(
                "接口类型" to "M.2 (NGFF) PCIe Gen 4.0 x4",
                "存储容量" to "2TB",
                "读取速度" to "最高 7450 MB/s",
                "写入速度" to "最高 6900 MB/s",
                "闪存类型" to "Samsung V-NAND 3bit TLC",
                "缓存" to "2GB LPDDR4",
                "保固服务" to "5年质保或 1200 TBW"
            ),
            stock = 250,
            image = "https://images.unsplash.com/photo-1563770660941-20978e870e26?auto=format&fit=crop&q=80&w=600",
            rating = 4.9f,
            reviewCount = 1480,
            reviews = listOf(
                ProductReview("硬盘评测员", 5, "测速确实跑满了7400M/S+，游戏加载进度条一闪而过，大文件对拷极其稳定！不愧是固态标杆。", "2026-06-25", likes = 43)
            )
        ),

        // Category: 显示器
        Product(
            id = "monitor_01",
            name = "戴尔 U2723QE 27英寸 4K 办公设计 IPS Black 显示器",
            category = "显示器",
            price = 3299.0,
            originalPrice = 3799.0,
            brand = "戴尔 (DELL)",
            model = "UltraSharp U2723QE",
            description = "设计工作者的终极利器！首款采用 IPS Black 技术的显示器，对比度提升至 2000:1。支持 90W Type-C 一线通，全面覆盖 98% DCI-P3 广色域，色彩还原无懈可击。",
            specs = mapOf(
                "屏幕尺寸" to "27英寸",
                "分辨率" to "4K (3840x2160)",
                "面板材质" to "IPS Black (硬件低蓝光)",
                "静态对比度" to "2000:1",
                "色域" to "98% DCI-P3 / 100% sRGB",
                "核心接口" to "HDMI, DP, RJ45, USB-C(支持90W供电)",
                "支架功能" to "升降、旋转、俯仰、左右旋转"
            ),
            stock = 60,
            image = "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&q=80&w=600",
            rating = 4.8f,
            reviewCount = 310,
            reviews = listOf(
                ProductReview("UI设计总监", 5, "黑位表现有明显提升，色彩比我的老屏幕准很多。Type-C直连我的MacBook，桌面只有一根线，太整洁了！", "2026-06-12", likes = 25)
            )
        ),

        // Category: 键盘
        Product(
            id = "keyboard_01",
            name = "Keychron Q1 Pro 客制化蓝牙无线机械键盘",
            category = "键盘",
            price = 999.0,
            originalPrice = 1199.0,
            brand = "Keychron",
            model = "Q1 Pro",
            description = "纯铝客制化极品！采用 Gasket 结构，全金属CNC精雕机身，支持蓝牙/有线三模连接，键线分离，全键热插拔，出厂自润高品质茶轴，搭配精美双色 PBT 键帽，软弹舒适，打字音清脆悦耳。",
            specs = mapOf(
                "机身材质" to "CNC 阳极氧化铝合金",
                "连接方式" to "蓝牙 5.1 / 2.4G无线 / Type-C有线",
                "按键布局" to "75% 布局 (81键)",
                "轴体" to "K Pro 自研润滑茶轴 (段落感)",
                "热插拔" to "全键支持 3脚/5脚 轴体热插拔",
                "电池容量" to "4000mAh"
            ),
            stock = 120,
            image = "https://images.unsplash.com/photo-1618384887929-16ec33fab9ef?auto=format&fit=crop&q=80&w=600",
            rating = 4.7f,
            reviewCount = 185,
            reviews = listOf(
                ProductReview("程序员小哥", 5, "铝合金的分量感十足，打字没有丝毫杂音，Gasket手感很温和，手指不累。绝对的生产力神器。", "2026-07-05", likes = 19)
            )
        ),

        // Category: 鼠标
        Product(
            id = "mouse_01",
            name = "罗技 G PRO X SUPERLIGHT 2 狗屁王二代无线游戏鼠标",
            category = "鼠标",
            price = 1099.0,
            originalPrice = 1299.0,
            brand = "罗技 (Logitech G)",
            model = "GPW 2",
            description = "轻量化传奇再升级！仅重 60g，全新 HERO 2 传感器，支持惊人的 32000 DPI，以及 LIGHTSPEED 疾速无线技术，搭载 LIGHTFORCE 混动光学微动，超长 95 小时续航，众多职业电竞选手御用神装。",
            specs = mapOf(
                "产品重量" to "约 60g (极其轻量)",
                "传感器" to "HERO 2 (最高 32000 DPI)",
                "连接技术" to "LIGHTSPEED 无线 / Type-C",
                "轮询率" to "最高 4000Hz (需接收器)",
                "按键微动" to "LIGHTFORCE 光学机械混动微动",
                "电池续航" to "约 95 小时"
            ),
            stock = 180,
            image = "https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?auto=format&fit=crop&q=80&w=600",
            rating = 4.9f,
            reviewCount = 890,
            reviews = listOf(
                ProductReview("CSGO老油条", 5, "轻飘飘的，拉枪急停特别稳，微动的反馈非常清脆。从狗一代升级过来的，充电口终于变成Type-C了！", "2026-06-20", likes = 37)
            )
        ),

        // Category: 耳机
        Product(
            id = "audio_01",
            name = "索尼 WH-1000XM5 头戴式无线主动降噪耳机",
            category = "耳机",
            price = 1999.0,
            originalPrice = 2499.0,
            brand = "索尼 (SONY)",
            model = "WH-1000XM5",
            description = "主动降噪新标杆！搭载双芯片系统（QN1+V1）与8麦克风阵列，实现行业领先的降噪水准。支持 LDAC 高解析度蓝牙传输，30小时超长续航，更轻量的人体工学设计，给你静谧纯净的高品质音乐世界。",
            specs = mapOf(
                "佩戴方式" to "包耳头戴式",
                "降噪系统" to "双芯片处理器 + 八麦克风系统",
                "音视频编码" to "LDAC, AAC, SBC",
                "续航时间" to "开启降噪约30小时 / 关闭降噪约40小时",
                "快充支持" to "充电3分钟，播放约5小时",
                "蓝牙版本" to "Bluetooth 5.2 (支持多点连接)"
            ),
            stock = 110,
            image = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&q=80&w=600",
            rating = 4.8f,
            reviewCount = 540,
            reviews = listOf(
                ProductReview("出差达人", 5, "在飞机、地铁上戴上它，周围瞬间安静得像在深夜书房。LDAC听无损音质非常有高级感，推荐购买！", "2026-06-10", likes = 22)
            )
        ),

        // Category: 音响
        Product(
            id = "speaker_01",
            name = "哈曼卡顿 Aura Studio 4 音乐琉璃四代 3D环绕音箱",
            category = "音响",
            price = 1899.0,
            originalPrice = 2199.0,
            brand = "哈曼卡顿 (Harman Kardon)",
            model = "Aura Studio 4",
            description = "声学与艺术的优雅融合！经典透明水母外壳，内置多色彩律动环境光，配备130W强劲额定输出，内置6个2.5英寸中高音扬声器+1个5.21英寸下沉式低音炮，带来无与伦比的360°立体环绕音效。",
            specs = mapOf(
                "额定功率" to "130W RMS (功力强劲)",
                "低音单元" to "132mm (5.2英寸) 低音扬声器",
                "中高音单元" to "6 x 40mm 中高音扬声器",
                "频响范围" to "45Hz - 20kHz",
                "环境照明" to "360度菱形律动氛围灯 (支持5种灯效主题)",
                "连接方式" to "蓝牙 4.2 / AUX 3.5mm 音频接口"
            ),
            stock = 40,
            image = "https://images.unsplash.com/photo-1545454675-3531b543be5d?auto=format&fit=crop&q=80&w=600",
            rating = 4.9f,
            reviewCount = 280,
            reviews = listOf(
                ProductReview("音乐发烧友", 5, "低音极其雄浑扎实，放在客厅里质感炸裂，光影律动随着音乐节奏摆动，简直是艺术品！", "2026-07-01", likes = 16)
            )
        ),

        // Category: 摄像头
        Product(
            id = "camera_01",
            name = "索尼 Alpha 7 IV 全画幅微单数码相机",
            category = "摄像头",
            price = 15499.0,
            originalPrice = 16999.0,
            brand = "索尼 (SONY)",
            model = "ILCE-7M4",
            description = "双栖旗舰！搭载约3300万像素全画幅Exmor R CMOS，新一代BIONZ XR影像处理器。支持4K 60p高规格录制、实时眼部追焦、防抖性能强，不论是风光人像静态摄影还是高阶视频Vlog，皆能完美胜任。",
            specs = mapOf(
                "传感器" to "约3300万像素 全画幅 Exmor R CMOS",
                "影像处理器" to "BIONZ XR (性能提升8倍)",
                "对焦点数" to "759个相位检测对焦点 (覆盖约94%)",
                "视频能力" to "4K 60p (Super 35) / 4K 30p (全画幅10bit 4:2:2)",
                "防抖系统" to "5轴防抖 (最高5.5档补正效果)",
                "屏幕规格" to "3.0英寸 侧翻触控可旋转屏"
            ),
            stock = 15,
            image = "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&q=80&w=600",
            rating = 4.9f,
            reviewCount = 145,
            reviews = listOf(
                ProductReview("摄影老法师", 5, "对焦速度极快，弱光噪点控制极其优异。直出色彩比三代好太多，翻转屏十分好用。", "2026-05-30", likes = 20)
            )
        ),

        // Category: 打印机
        Product(
            id = "printer_01",
            name = "惠普 M232dw 激光无线双面多功能一体机",
            category = "打印机",
            price = 1199.0,
            originalPrice = 1499.0,
            brand = "惠普 (HP)",
            model = "M232dw",
            description = "中小企业与居家办公首选！集打印、复印、扫描于一体的高效黑白激光一体机。支持自动双面打印，打印速度高达29页/分钟，拥有卓越的无线Wi-Fi连接与微信小程序便捷直印功能。",
            specs = mapOf(
                "产品类型" to "黑白激光多功能一体机",
                "功能" to "打印 / 复印 / 扫描",
                "打印速度" to "高达 29 页/分钟 (单面)",
                "双面打印" to "支持自动双面 (速度达18页/分钟)",
                "连接技术" to "双频 Wi-Fi, 蓝牙, 千兆网口, 微信直印",
                "月打印量" to "推荐最高 20000 页"
            ),
            stock = 50,
            image = "https://images.unsplash.com/photo-1612815154858-60aa4c59eaa6?auto=format&fit=crop&q=80&w=600",
            rating = 4.7f,
            reviewCount = 210,
            reviews = listOf(
                ProductReview("SOHO店主", 5, "双面打印省纸又方便。可以用手机微信直接打文档，不卡纸，速度和清晰度完全符合商务标准。", "2026-06-05", likes = 11)
            )
        ),

        // Category: 网络设备
        Product(
            id = "router_01",
            name = "华硕 ROG Rapture GT6 魔方幻无线电竞路由器 套装",
            category = "网络设备",
            price = 2399.0,
            originalPrice = 2799.0,
            brand = "华硕 (ASUS)",
            model = "ROG GT6 (2只装)",
            description = "别墅大户型无缝覆盖！ROG专属电竞魔方，支持三频 WiFi 6，极限带宽达10000Mbps。内置9根隐藏式高增益天线与ROG电竞加速网线，无缝Mesh组网，带给您极低延迟、超强穿墙的满格网络享受。",
            specs = mapOf(
                "网络协议" to "Wi-Fi 6 (802.11ax), 支持三频",
                "无线速率" to "高达 10000 Mbps (2.4G+5G_1+5G_2)",
                "天线规格" to "9 根高功率内置全向天线",
                "覆盖范围" to "推荐两只装覆盖 300-500 平方米",
                "特色端口" to "2.5G 自适应网口",
                "电竞加速" to "专属三级手游/PC电竞加速引擎"
            ),
            stock = 35,
            image = "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?auto=format&fit=crop&q=80&w=600",
            rating = 4.8f,
            reviewCount = 95,
            reviews = listOf(
                ProductReview("豪宅住户", 5, "三层大别墅，以前死角特别多，放了两只GT6做无感漫游，玩王者和吃鸡从卧室走到地下室延迟稳定在20ms内！", "2026-07-04", likes = 15)
            )
        ),

        // Category: 智能家居
        Product(
            id = "smarthome_01",
            name = "小米 智能中枢网关 全屋智能多模中枢",
            category = "智能家居",
            price = 299.0,
            originalPrice = 349.0,
            brand = "小米 (Xiaomi)",
            model = "智能中枢网关",
            description = "小米全屋智能的‘大脑’！支持蓝牙、蓝牙Mesh以及Zigbee三种通信协议，本地化联动逻辑在断网时仍可顺畅运行，四核处理器稳定联动，轻松掌控家中所有智能传感器、灯具及家电设备。",
            specs = mapOf(
                "核心大脑" to "全自研本地中枢架构 (断网可用)",
                "无线连接" to "Wi-Fi 双频, 蓝牙 5.0, 蓝牙Mesh, Zigbee 3.0",
                "处理器" to "四核 1.5GHz 强劲主频芯片",
                "接口" to "RJ45有线网口 (保障传输稳定)",
                "联动设备数" to "单台网关推荐连接 200+ 设备"
            ),
            stock = 200,
            image = "https://images.unsplash.com/photo-1558002038-1055907df827?auto=format&fit=crop&q=80&w=600",
            rating = 4.7f,
            reviewCount = 520,
            reviews = listOf(
                ProductReview("智能发烧友", 5, "蓝牙Mesh设备配对极其迅速，本地执行延时低了很多。有线网口插上很省心，极少掉线。", "2026-06-18", likes = 12)
            )
        ),

        // Category: 游戏设备
        Product(
            id = "game_01",
            name = "索尼 PlayStation 5 Slim 轻薄版游戏主机 1TB",
            category = "游戏设备",
            price = 2999.0,
            originalPrice = 3599.0,
            brand = "索尼 (SONY)",
            model = "PS5 Slim (光驱版)",
            description = "游戏世界的大门！全新轻薄设计，体积缩减 30%，内置 1TB 定制超高速 SSD 实现闪电般的加载速度。支持 4K 120Hz、HDR 以及先进的光线追踪技术，搭配 DualSense 触觉反馈手柄，身临其境感受次世代大作魔力。",
            specs = mapOf(
                "中央处理器" to "AMD Zen 2 架构 (8核心 / 16线程)",
                "图形处理器" to "AMD RDNA 2 基于 10.3 TFLOPS 光追单元",
                "内存/显存" to "16GB GDDR6",
                "存储空间" to "定制 1TB 高速 NVMe SSD (读取达5.5GB/s)",
                "音效支持" to "Tempest 3D 音效技术",
                "画面输出" to "支持 4K 120Hz / 8K / VRR 可变刷新率"
            ),
            stock = 80,
            image = "https://images.unsplash.com/photo-1606813907291-d86efa9b94db?auto=format&fit=crop&q=80&w=600",
            rating = 4.9f,
            reviewCount = 610,
            reviews = listOf(
                ProductReview("黑悟空通关者", 5, "slim版真的很小巧，不占地方，4K下画质太震撼了，手柄的震动和扳机阻尼感非常逼真，无敌！", "2026-06-28", likes = 41)
            )
        ),

        // Category: 办公用品
        Product(
            id = "office_01",
            name = "赫曼米勒 Aeron 经典人体工学办公椅 B型 经典矿石白",
            category = "办公用品",
            price = 11999.0,
            originalPrice = 13999.0,
            brand = "赫曼米勒 (Herman Miller)",
            model = "Aeron B-Size",
            description = "办公室的‘劳斯莱斯’！经典人体工学设计，革命性 Pellicle 悬浮网面阻燃透气。PostureFit SL 双脑后背脊椎托护，全方位置顶承托，可调节扶手与仰角仰力，护腰神器，大幅降低久坐对身体的职业伤害。",
            specs = mapOf(
                "规格级别" to "B号 (标准规格, 适配大部分人群)",
                "面料" to "自研 8Z Pellicle 渐进式弹性编织网面",
                "背部承托" to "PostureFit SL 骶骨调节支撑系统",
                "扶手调节" to "4D 可升降、可角度偏转及前后移动扶手",
                "倾仰范围" to "三段式倾仰锁定 + 仰角控制 + 前倾模式",
                "保修服务" to "高达 12年 官方品质保障"
            ),
            stock = 15,
            image = "https://images.unsplash.com/photo-1505797149-43b0069ec26b?auto=format&fit=crop&q=80&w=600",
            rating = 4.9f,
            reviewCount = 85,
            reviews = listOf(
                ProductReview("程序员颈椎病患者", 5, "以前坐几个小时腰酸背痛。换了Aeron，支撑性爆棚，大腿前面也没有压迫感，12年质保，贵有贵的道理！", "2026-04-20", likes = 35)
            )
        )
    )

    // Coupon lists
    val coupons = listOf(
        Coupon("COUPON_100", "全品类满1000减100优惠券", 100.0, 1000.0),
        Coupon("COUPON_500", "数码办公满5000减500大额券", 500.0, 5000.0),
        Coupon("EASYTECH_WELCOME", "新人专享满100减50优惠券", 50.0, 100.0),
        Coupon("VIP_FREE_SHIP", "VIP免运费专用券", 15.0, 0.0)
    )

    val brands = listOf(
        "华为 (Huawei)",
        "小米 (Xiaomi)",
        "联想 (Lenovo)",
        "Apple",
        "华硕 (ASUS)",
        "索尼 (SONY)",
        "戴尔 (DELL)",
        "罗技 (Logitech G)",
        "哈曼卡顿 (Harman Kardon)",
        "美商海盗船 (Corsair)",
        "三星 (Samsung)",
        "AMD",
        "Keychron",
        "惠普 (HP)",
        "赫曼米勒 (Herman Miller)"
    )
}
