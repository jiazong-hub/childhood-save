package com.childhoodsave.app

/** 一个带小标题的说明段落。用于隐私政策、许可页和帮助页。 */
data class InfoSection(val heading: String, val body: String)

/**
 * 关于页、隐私政策、版权与开源许可、使用帮助的正式文案。
 * 按当前启动器语言返回中文或英文；不改变生效日期与隐私政策版本号。
 */
object LegalContent {
    private val english: Boolean get() = LanguageManager.current == AppLanguage.EN
    private fun t(zh: String, en: String): String = if (english) en else zh

    /** 开发者署名保持专名，不翻译。 */
    const val DEVELOPER = "童年的你"
    const val CONTACT_EMAIL = "hello.zkyang@gmail.com"
    val EFFECTIVE_DATE: String get() = t("2026 年 12 月 18 日", "December 18, 2026")
    const val PRIVACY_VERSION = "1.0"

    val ABOUT_INTENT_TITLE: String
        get() = t("把小时候还给你", "Giving you back your childhood")
    val ABOUT_INTENT: String
        get() = t(
            "那些曾陪你度过许多个下午的经典游戏，值得在今天的屏幕上重新运行。" +
                "我们想留住的，不只是游戏本身，还有当年坐在屏幕前的那份专注、好奇与简单的快乐。" +
                "时光一直向前走，愿这些熟悉的画面和声音，仍能在某个闲暇的下午，把小时候还给你。",
            "Those classic games that once filled so many afternoons deserve to run again on today's screens. " +
                "What we hope to keep is more than the games themselves: it is the focus, the curiosity and the simple joy of " +
                "sitting in front of the screen all those years ago. Time keeps moving on — may these familiar sights and sounds " +
                "still bring your childhood back to you on some quiet afternoon."
        )

    val PRIVACY_INTRO: String
        get() = t(
            "童年存档（包名 com.childhoodsave.app，下称「本应用」）由开发者「童年的你」（下称「我们」）提供。" +
                "我们重视你的隐私。本政策说明在你使用本应用时，我们如何处理相关信息。",
            "Childhood Save (package name com.childhoodsave.app, referred to below as “this app”) is provided by the developer " +
                "童年的你 (“we”, “us”). We respect your privacy. This policy explains how we handle information when you use this app."
        )

    val PRIVACY_SECTIONS: List<InfoSection>
        get() = listOf(
            InfoSection(
                t("一、我们收集的信息", "1. Information we collect"),
                t(
                    "本应用无需注册或登录，不收集你的姓名、电话号码、通讯录、地理位置、设备标识符等个人信息，" +
                        "也未集成广告、统计分析或崩溃上报等第三方 SDK。开发者不会通过本应用获得你的个人信息。",
                    "This app requires no registration or sign-in. We do not collect personal information such as your name, phone number, " +
                        "contacts, location or device identifiers. The app contains no advertising, analytics or crash-reporting third-party SDKs. " +
                        "The developer does not obtain your personal information through this app."
                )
            ),
            InfoSection(
                t("二、仅保存在你设备上的信息", "2. Information stored only on your device"),
                t(
                    "为提供启动器功能，本应用会在你的设备本地保存：设置（如主题等偏好）、已安装游戏清单及版本、收藏、" +
                        "目录缓存、下载或导入的游戏包及封面、游戏存档（Flash 存档文件，以及 Web 游戏在 WebView 中的本地存储）。" +
                        "每款游戏的游玩时长及总时长也仅保存在本机，用于在「我的游戏」中显示；卸载启动器后随应用私有数据删除。" +
                        "上述信息保存在应用私有目录或系统 WebView 数据中，本应用不会将其上传给开发者。",
                    "To provide the launcher's functions, this app stores the following locally on your device: settings (such as theme " +
                        "preferences), the list and versions of installed games, favorites, the catalog cache, downloaded or imported game " +
                        "packages and covers, and game saves (Flash save files and the local storage of Web games inside WebView). " +
                        "Per-game and total play time is also stored only on this device for the My Games screen and is removed when the launcher is uninstalled. " +
                        "This information is stored in the app's private directories or in system WebView data and is not uploaded to the developer."
                )
            ),
            InfoSection(
                t("三、联网情形", "3. When the app connects to the internet"),
                t(
                    "仅当本版本配置了在线目录或更新地址时，本应用才会在启动时或你主动刷新时通过 HTTPS 获取目录文件；" +
                        "在你浏览、下载或更新时获取封面、游戏包、启动器更新清单及 APK。相关请求发往配置的托管服务（如 GitHub），" +
                        "该服务可能按其规则记录常规访问信息（如 IP 地址、访问时间等），并适用其自身的隐私政策。" +
                        "若版本未配置相关地址，本应用不会发起上述请求。你也可以在不联网的情况下使用已安装的游戏。",
                    "Only when this build has an online catalog or update address configured does the app fetch the catalog over HTTPS at " +
                        "startup or when you refresh it; covers, game packages, the launcher update manifest and APKs are fetched when you " +
                        "browse, download or update. These requests go to the configured hosting service (such as GitHub), which may log " +
                        "routine access information (such as IP address and access time) under its own rules and privacy policy. " +
                        "If no such address is configured, the app makes none of these requests. Installed games can also be used without " +
                        "an internet connection."
                )
            ),
            InfoSection(
                t("四、权限与文件访问", "4. Permissions and file access"),
                t(
                    "INTERNET 权限：用于上述联网功能。\n" +
                        "VIBRATE 权限：仅用于游戏内震动反馈（WebView 的 navigator.vibrate() 及内嵌原生运行时的游戏内震动）；不读取或上传任何信息。\n" +
                        "REQUEST_INSTALL_PACKAGES 权限：仅在你确认启动器更新后，将经过校验的 APK 交给 Android 系统安装器，" +
                        "由你在系统界面确认安装；本应用不会静默安装。\n" +
                        "导入、恢复与备份通过系统文件选择器进行，本应用仅能读取你明确选择并授权的文件。" +
                        "本应用不申请存储、相机、麦克风、位置、通讯录等权限。",
                    "INTERNET: used for the online features described above.\n" +
                        "VIBRATE: used only for in-game vibration feedback (WebView navigator.vibrate() and in-game vibration in embedded native runtimes); it reads or uploads no information.\n" +
                        "REQUEST_INSTALL_PACKAGES: only after you confirm a launcher update does the app hand a verified APK to the Android " +
                        "system installer; you confirm installation in the system UI. The app never installs updates silently.\n" +
                        "Imports, restores and backups use the system file picker; the app can read only files you explicitly select and " +
                        "authorise. The app does not request storage, camera, microphone, location, contacts or similar permissions."
                )
            ),
            InfoSection(
                t("五、信息的保存、删除与卸载", "5. Data retention, deletion and uninstallation"),
                t(
                    "本应用的数据均保存在你的设备上。本应用不提供云同步，也未启用系统云备份。" +
                        "卸载本应用会删除其应用私有数据（包括已安装的游戏包、游戏存档、收藏与设置）；" +
                        "在应用内卸载单款游戏时，默认保留该游戏的存档。你可以在「我的游戏」的存储卡中查看存储用量并清理目录封面。" +
                        "\n若你通过电子邮件与我们联系，所提供邮箱地址与内容仅用于回复及处理问题，不会用于营销；" +
                        "你可以通过同一邮箱请求删除。",
                    "All data is stored on your device. We do not provide cloud sync and system cloud backup is disabled. " +
                        "Uninstalling this app deletes its private data (including installed game packages, game saves, favorites and " +
                        "settings). When you uninstall a single game inside the app, that game's saves are kept by default. You can view " +
                        "storage usage and clear catalog covers from the storage card in “My Games”.\n" +
                        "If you contact us by email, the address and message you provide are used only to reply and resolve the issue, not " +
                        "for marketing; you may request deletion through the same address."
                )
            ),
            InfoSection(
                t("六、未成年人", "6. Minors"),
                t(
                    "本应用不会有意收集未成年人的个人信息。",
                    "This app does not knowingly collect personal information from minors."
                )
            ),
            InfoSection(
                t("七、第三方服务", "7. Third-party services"),
                t(
                    "本应用包含的开源组件仅在设备本地运行，不向开发者传输数据。点击源码、发布页等链接会打开浏览器并离开本应用；" +
                        "相关页面由第三方运营，适用其自身的隐私政策。",
                    "The open-source components included in this app run only locally on your device and do not transmit data to the " +
                        "developer. Tapping links such as the source code or release page opens a browser and leaves this app; those pages " +
                        "are operated by third parties under their own privacy policies."
                )
            ),
            InfoSection(
                t("八、政策的更新与联系", "8. Policy updates and contact"),
                t(
                    "本政策更新时，我们会在本页标注新的生效日期；重大变更会在版本说明中提示。" +
                        "如对本政策有任何疑问，或希望行使与你的信息有关的权利，请联系：童年的你，hello.zkyang@gmail.com。",
                    "When this policy is updated, we will show a new effective date on this page; material changes will be noted in the " +
                        "release notes. If you have questions about this policy or wish to exercise rights concerning your information, " +
                        "contact: 童年的你, hello.zkyang@gmail.com."
                )
            )
        )

    val COPYRIGHT_SECTIONS: List<InfoSection>
        get() = listOf(
            InfoSection(
                t("一、本应用的版权与许可", "1. Copyright and licence for this app"),
                t(
                    "除第三方组件及另有说明的内容外，童年存档的界面设计、程序代码、文字与图标由开发者" +
                        "「童年的你」创作，Copyright © 2026 童年的你。\n" +
                        "本应用源代码及数据包规范文档，以 GNU General Public License version 3" +
                        "（GPL-3.0）许可证发布；许可证全文见随应用附带的《GNU General Public License v3.0》文本与项目仓库中的 LICENSE 文件。" +
                        "在遵守该许可证的前提下，你可以使用、修改和分发。",
                    "Except for third-party components and content noted otherwise, the interface design, program code, text and icons " +
                        "of Childhood Save were created by the developer 童年的你, Copyright © 2026 童年的你.\n" +
                        "The source code of this app and the data-package specification documents are " +
                        "released under the GNU General Public License version 3 (GPL-3.0); the full licence text is provided with the app " +
                        "and in the LICENSE file of the project repository. You may use, modify and distribute them subject to that licence."
                )
            ),
            InfoSection(
                t("二、游戏内容", "2. Game content"),
                t(
                    "本应用不附带游戏本体。你通过导入或下载获得的游戏，其图像、声音、文字、玩法等内容的著作权及其他权利" +
                        "归各原作者或权利人所有，不因本应用的开源许可证而改变。游戏的原作者与权利人以数据包或下载来源页的标注为准。\n" +
                        "本应用与上述权利人不存在隶属、赞助、认可或合作关系，除非另有书面说明。请仅导入或下载你有权使用的内容。" +
                        "如你是权利人并认为相关内容侵犯了你的合法权利，请通过 hello.zkyang@gmail.com 联系我们，我们会及时核实并处理。",
                    "This app does not include games themselves. The graphics, sound, text, gameplay and other content of games you obtain " +
                        "by import or download remain the copyright and other rights of their respective authors or rights holders and are " +
                        "not affected by this app's open-source licence. The authors and rights holders stated in the data package or on the " +
                        "download source page prevail.\n" +
                        "This app has no affiliation with, sponsorship by, endorsement from or partnership with those rights holders unless " +
                        "stated otherwise in writing. Please import or download only content you have the right to use. If you are a rights " +
                        "holder and believe content infringes your rights, contact us at hello.zkyang@gmail.com; we will verify and address it " +
                        "promptly."
                )
            ),
            InfoSection(
                t("三、第三方开源组件", "3. Third-party open-source components"),
                t(
                    "本应用包含以下第三方开源软件，其版权归各自贡献者所有，并依据各自的许可证使用：\n" +
                        "· Ruffle — Flash 运行时，MIT License 或 Apache License 2.0（双许可）；\n" +
                        "· AndroidX WebKit、Core、Annotation、Collection、Lifecycle 等运行时组件 — Apache License 2.0；\n" +
                        "· Kotlin Standard Library、JetBrains Annotations — Apache License 2.0；\n" +
                        "· SDL3（zlib）、LLVM libc++（Apache-2.0 with LLVM exception）、FreeType（FTL）、libjpeg-turbo（IJG/BSD-3-Clause）、stb（MIT/Public Domain）、Wine Wingdings（LGPL-2.1+）— 随内嵌原生运行时分发。\n" +
                        "· Bounce RE（MIT，© 2026 Zacharias Xenakis）、Rust 标准库（MIT 或 Apache-2.0）及 Rust 依赖 — 随内嵌 Bounce 运行时分发。\n" +
                        "具体版本及完整清单见“第三方组件说明”；相关许可证全文可在本页查看。游戏原版素材和署名不在本软件清单中。",
                    "This app includes the following third-party open-source software, owned by their respective contributors and used " +
                        "under their respective licences:\n" +
                        "· Ruffle — Flash runtime, MIT License or Apache License 2.0 (dual-licensed);\n" +
                        "· AndroidX runtime components including WebKit, Core, Annotation, Collection and Lifecycle — Apache License 2.0;\n" +
                        "· Kotlin Standard Library and JetBrains Annotations — Apache License 2.0;\n" +
                        "· SDL3 (zlib), LLVM libc++ (Apache-2.0 with LLVM exception), FreeType (FTL), libjpeg-turbo (IJG/BSD-3-Clause), stb (MIT/Public Domain) and Wine Wingdings (LGPL-2.1+) — shipped with the embedded native runtime.\n" +
                        "· Bounce RE (MIT, © 2026 Zacharias Xenakis), the Rust Standard Library (MIT or Apache-2.0) and Rust dependencies — shipped with the embedded Bounce runtime.\n" +
                        "See Third-party components for exact versions and the full inventory; licence texts are available from this page. Original game content and credits are not part of this software list."
                )
            ),
            InfoSection(
                t("四、致谢", "4. Acknowledgements"),
                t(
                    "感谢所有经典游戏的作者、权利人与开源社区的贡献者。正是他们对游戏与分享精神的珍视，" +
                        "让这些童年记忆得以在今天的设备上继续运行。",
                    "Our thanks to all the authors and rights holders of classic games and to the contributors of the open-source " +
                        "community. Their care for games and the spirit of sharing is what lets these childhood memories keep running on " +
                        "today's devices."
                )
            ),
            InfoSection(
                t("五、免责声明", "5. Disclaimer"),
                t(
                    "本应用按「现状」提供，不作任何明示或默示的担保。在适用法律允许的最大范围内，" +
                        "开发者不对因使用本应用而产生的损失承担责任。",
                    "This app is provided “as is”, without any express or implied warranty. To the maximum extent permitted by " +
                        "applicable law, the developer is not liable for any loss arising from use of this app."
                )
            )
        )

    val HELP_SECTIONS: List<InfoSection>
        get() = listOf(
            InfoSection(
                t("获得游戏", "Getting games"),
                t(
                    "游戏以独立的数据包提供。你可以在「游戏库」查看已配置的在线目录，也可以从你信任的来源获取数据包后手动导入。" +
                        "本应用不预装任何游戏。",
                    "Games are provided as independent data packages. You can browse the configured online catalog in “Library”, or obtain " +
                        "a data package from a source you trust and import it manually. This app does not preinstall any games."
                )
            ),
            InfoSection(
                t("导入数据包", "Importing a data package"),
                t(
                    "「游戏库」中游戏的「本地导入」按钮，以及「我的游戏」页的「本地导入」按钮，都可以打开系统文件选择器。" +
                        "选中 .csgame 文件后，应用会先校验再安装；读取过程中可以取消，失败时可以直接重试。",
                    "The “Local import” button on a game in “Library” and the “Local import” button on the “My Games” page both open the " +
                        "system file picker. After you select a .csgame file, the app verifies it before installing. Reading can be cancelled " +
                        "and a failed import can be retried directly."
                )
            ),
            InfoSection(
                t("离线游玩", "Playing offline"),
                t(
                    "安装完成后，游戏可完全离线运行。已安装的游戏会出现在「我的游戏」中，可直接开始。",
                    "Once installed, a game can run fully offline. Installed games appear in “My Games” and can be started directly."
                )
            ),
            InfoSection(
                t("关于存档", "About saves"),
                t(
                    "游戏存档保存在本机应用数据中。卸载游戏默认保留存档与收藏；卸载启动器会清除应用数据。",
                    "Game saves are stored in the app's local data. Uninstalling a game keeps its saves and favorites by default; " +
                        "uninstalling the launcher deletes the app's data."
                )
            ),
            InfoSection(
                t("关于原版内容", "About original content"),
                t(
                    "启动器不修改游戏本体；画面、玩法与完整舞台以数据包内的原版内容为准。部分游戏没有存档，退出即结束本局，这是原版规则。",
                    "The launcher does not modify the game itself; graphics, gameplay and the full stage follow the original content in the " +
                        "data package. Some games have no saves, so exiting ends the current round — that is the original rule."
                )
            )
        )

    val ABOUT_FOOTER: String
        get() = t(
            "© 2026 童年的你\n游戏内容版权归各原作者或权利人所有",
            "© 2026 童年的你\nGame content is copyright of its respective authors or rights holders"
        )
}
