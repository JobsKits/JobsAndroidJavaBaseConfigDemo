const $ = id => document.getElementById(id)
// 列顺序和 preferences.js 的 languages 保持一致。包名、路径与命令不翻译。
const words = {
  lab: ["交互体验","Playground","互動體驗","སྤེལ་རེས་ཉམས་མྱོང་།","体験ラボ","Démonstration","Práctica","Ausprobieren","Демонстрация","체험하기"],
  labIntro: ["在手机预览里试用示例，或搜索下方 {n} 个入口。Android 平板上，目录和抽屉会随分屏宽度调整。","Try the phone preview or search {n} entries below. On Android tablets, the list and drawer resize in split screen.","在手機預覽中試用範例，或搜尋下方 {n} 個入口。Android 平板上的目錄和側欄會隨分割畫面寬度調整。","ཁ་པར་གྱི་སྔོན་ལྟར་ཚོད་ལྟ་བྱེད་པའམ་གཤམ་གྱི་དཀར་ཆག་ {n} ནས་འཚོལ། Android ལེབ་གློག་གི་བརྙན་ཡོལ་བགོས་སྐབས་དཀར་ཆག་དང་གཞོགས་སྡེའི་ཞེང་ཚད་འགྱུར།","スマートフォンのプレビューで試すか、下の {n} 件から検索できます。Android タブレットでは分割画面に合わせて一覧とメニューの幅が変わります。","Testez l’aperçu sur téléphone ou cherchez parmi {n} entrées. Sur tablette Android, la liste et le menu s’adaptent à l’écran partagé.","Prueba la vista de teléfono o busca entre {n} ejemplos. En tabletas Android, la lista y el menú se ajustan a la pantalla dividida.","Teste die Handyvorschau oder durchsuche {n} Einträge. Auf Android-Tablets passen sich Liste und Menü der geteilten Ansicht an.","Откройте пример на макете телефона или найдите его среди {n} записей. На планшете Android список и меню подстраиваются под ширину окна.","휴대폰 미리보기에서 체험하거나 아래 {n}개 항목을 검색하세요. Android 태블릿에서는 분할 화면 너비에 따라 목록과 메뉴가 조절됩니다."],
  labHome: ["首页","Home","首頁","གཙོ་ངོས།","ホーム","Accueil","Inicio","Start","Главная","홈"],
  labRotate: ["拖动边框旋转，点此复位","Drag the frame to rotate. Tap to reset.","拖曳邊框旋轉，點此重設","མཐའ་འཐེན་ནས་སྐོར། མནན་ནས་བསྐྱར་སྒྲིག","枠をドラッグで回転、タップでリセット","Faites pivoter le cadre ou cliquez pour le réinitialiser","Arrastra el marco para girar o pulsa para restablecer","Zum Drehen Rahmen ziehen, zum Zurücksetzen klicken","Тяните за рамку для поворота. Нажмите для сброса.","테두리를 끌어 회전하고 눌러서 초기화하세요."],
  labGroup: ["全部分组","All groups","全部群組","ཚོགས་པ་ཚང་མ།","すべてのグループ","Tous les groupes","Todos los grupos","Alle Gruppen","Все группы","모든 그룹"],
  labSearch: ["搜索示例或路由","Search demos or routes","搜尋範例或路由","དཔེ་མཚོན་འཚོལ།","デモやルートを検索","Rechercher une démo","Buscar ejemplos o rutas","Beispiel oder Route suchen","Поиск примеров и путей","예제 또는 경로 검색"],
  labEmpty: ["没有匹配的示例","No matching demos","沒有符合的範例","མཐུན་པའི་དཔེ་མཚོན་མེད།","該当するデモがありません","Aucune démo trouvée","No hay resultados","Keine Treffer","Нет совпадений","일치하는 예제 없음"],
  labSource: ["查看源码","View source","查看原始碼","འབྱུང་ཁུངས་ལྟ།","ソースを見る","Voir le code","Ver código","Quellcode","Исходный код","소스 보기"],
  labMode: ["网页模拟","Web simulation","網頁模擬","དྲ་ངོས་ལད་ཟློས།","ウェブ上の再現","Simulation web","Simulación web","Websimulation","Веб-симуляция","웹 시뮬레이션"],
  labWeb: ["应用 Web 版","Web app","應用程式網頁版","དྲ་ངོས་མཉེན་ཆས།","ウェブ版","Application web","Aplicación web","Webanwendung","Веб-приложение","웹 앱"],
  labCaution: ["设备权限、原生服务和联网结果以实际运行环境为准。请使用示例数据。","Use sample data. Permissions, native services and network results depend on the actual device.","裝置權限、原生服務和連線結果以實際執行環境為準。請使用範例資料。","དཔེ་མཚོན་གྱི་གཞི་གྲངས་སྤྱོད། ཆོག་མཆན་དང་དྲ་རྒྱ་སྒྲིག་ཆས་ལ་རག་ལས།","サンプルデータをご利用ください。権限や通信、端末の機能は実機でご確認ください。","Utilisez des données fictives. Les autorisations, services natifs et connexions dépendent de l’appareil.","Usa datos de prueba. Los permisos, los servicios y la red dependen del dispositivo.","Bitte Beispieldaten verwenden. Berechtigungen, Systemdienste und Netzwerk auf dem Gerät prüfen.","Используйте тестовые данные. Разрешения, системные службы и сеть зависят от устройства.","예시 데이터를 사용하세요. 권한, 기기 기능, 네트워크 결과는 실제 기기에서 확인하세요."],
  labMore: ["同组示例","In this group","同組範例","ཚོགས་གཅིག་གི་དཔེ།","同じグループのデモ","Dans ce groupe","En este grupo","In dieser Gruppe","В этой группе","같은 그룹"],
  labGroups: ["功能分组","Groups","功能分組","སྡེ་ཚན།","グループ","Groupes","Grupos","Gruppen","Группы","그룹"],
  labDemos: ["示例入口","Demos","範例入口","དཔེ་མཚོན།","デモ","Exemples","Ejemplos","Beispiele","Примеры","예제"],
  lede: ["从 Java 宿主、独立示例和库模块追踪 Gradle 声明，检查组件边界。","Follow Gradle declarations across Java modules and their consumers.","查看 Java 主程式、程式庫模組和獨立範例間的 Gradle 相依關係。","Java གཙོ་བོ་དང་དཔེ་མཛོད། དཔེ་མཚོན་བཅས་ཀྱི་ Gradle རྟེན་འབྲེལ་ལ་ལྟ།","Java のホスト、ライブラリ、独立したサンプルの Gradle 依存関係を確認します。","Explorez les dépendances Gradle de l’application Java, des bibliothèques et des exemples autonomes.","Explora las dependencias de Gradle entre la aplicación Java, las bibliotecas y los ejemplos independientes.","Gradle-Abhängigkeiten zwischen Java-App, Bibliotheken und eigenständigen Beispielen erkunden.","Связи Gradle между приложением на Java, библиотеками и отдельными примерами.","Java 앱과 라이브러리 모듈, 독립 예제 간의 Gradle 의존성을 확인하세요."],
  hook: ["在 :app:preBuild 和 verifyJobsByGradle 前读取声明，不依赖远程解析。","Before :app:preBuild and verifyJobsByGradle. No remote resolution needed.","在 :app:preBuild 和 verifyJobsByGradle 前讀取宣告，無須遠端解析。",":app:preBuild དང་ verifyJobsByGradle སྔོན་ལ་གསལ་བསྒྲགས་ཀློག དྲ་རྒྱ་མི་དགོས།",":app:preBuild と verifyJobsByGradle の前に宣言を読み込みます。リモート解決は不要です。","Avant :app:preBuild et verifyJobsByGradle, sans résolution distante.","Antes de :app:preBuild y verifyJobsByGradle, sin resolución remota.","Vor :app:preBuild und verifyJobsByGradle, ohne Remote-Auflösung.","Перед :app:preBuild и verifyJobsByGradle. Удалённое разрешение не требуется.",":app:preBuild 및 verifyJobsByGradle 전에 읽습니다. 원격 확인은 필요 없습니다."],
  graph: ["依赖图谱","Dependencies","相依圖","རྟེན་འབྲེལ།","依存関係","Dépendances","Dependencias","Abhängigkeiten","Зависимости","의존성"],
  bazelSetup: ["准备依赖","Setup","準備依賴","གྲ་སྒྲིག","依存関係の準備","Préparation","Preparación","Vorbereitung","Подготовка","환경 준비"],
  bazelBuild: ["构建","Build","建置","བཟོ་སྐྲུན།","ビルド","Compilation","Compilación","Build","Сборка","빌드"],
  bazelCheck: ["校验（二选一）","Checks (choose one)","檢查（二選一）","ཞིབ་བཤེར། གཅིག་འདེམས།","検証（どちらか一方）","Vérification au choix","Verificación (elige una)","Prüfung (eine Option)","Проверка на выбор","검증 (하나 선택)"],
  bazelOther: ["单独构建","Other builds","單獨建置","ལོགས་སུ་བཟོ་སྐྲུན།","個別ビルド","Autres cibles","Otros destinos","Weitere Ziele","Другие цели","개별 빌드"],
  bazelOutput: ["构建产物","Build output","建置輸出","གྲུབ་འབྲས།","ビルド成果物","Fichiers générés","Resultados","Build-Ausgabe","Результат сборки","빌드 결과"],
  bazelHow: ["在工程根目录执行。Gradle 需要 JDK 25 和 Android SDK。","Run from the project root. Gradle requires JDK 25 and the Android SDK.","請在專案根目錄執行。Gradle 需要 JDK 25 和 Android SDK。","ལས་གཞིའི་རྩ་བའི་སྣོད་ནང་ནས་ལག་བསྟར་བྱོས། Gradle ལ་ JDK 25 དང་ Android SDK དགོས།","プロジェクトのルートで実行します。Gradle には JDK 25 と Android SDK が必要です。","Exécutez ces commandes à la racine du projet. Gradle requiert le JDK 25 et le SDK Android.","Ejecuta los comandos desde la raíz del proyecto. Gradle requiere JDK 25 y el SDK de Android.","Im Projektstamm ausführen. Gradle benötigt JDK 25 und das Android SDK.","Запускайте из корня проекта. Для Gradle нужны JDK 25 и Android SDK.","프로젝트 루트에서 실행하세요. Gradle에는 JDK 25와 Android SDK가 필요합니다."],
  sources: ["数据来源","Sources","資料來源","ཁུངས།","データソース","Sources","Fuentes","Quellen","Источники","출처"],
  catalog: ["组件目录","Components","元件目錄","གྲུབ་ཆའི་དཀར་ཆག","コンポーネント一覧","Catalogue de composants","Catálogo de componentes","Komponentenkatalog","Каталог компонентов","컴포넌트 목록"],
  system: ["跟随系统","System","跟隨系統","མ་ལག་ལ་བསྟུན།","システム","Système","Sistema","System","Система","시스템 설정"],
  day: ["白天","Light","白天","འོད་གསལ།","ライト","Clair","Claro","Hell","Светлая","라이트"],
  night: ["黑夜","Dark","黑夜","མུན་ནག","ダーク","Sombre","Oscuro","Dunkel","Тёмная","다크"],
  theme: ["主题","Theme","主題","བརྗོད་གཞི།","テーマ","Thème","Tema","Design","Тема","테마"],
  language: ["语言","Language","語言","སྐད་ཡིག","言語","Langue","Idioma","Sprache","Язык","언어"],
  declared: ["声明","Declared","宣告","གསལ་བསྒྲགས།","宣言","Déclarées","Declaradas","Deklariert","Заявлено","선언"],
  resolved: ["锁定","Resolved","鎖定","གཏན་འཁེལ།","固定","Résolues","Resueltas","Aufgelöst","Закреплено","고정"],
  copy: ["复制节点","Copy node","複製節點","ཚིགས་བཤུ།","ノードをコピー","Copier le nœud","Copiar nodo","Knoten kopieren","Копировать узел","노드 복사"],
  copied: ["已复制","Copied","已複製","འདྲ་བཤུས་ཟིན།","コピーしました","Copié","Copiado","Kopiert","Скопировано","복사됨"],
  search: ["搜索包名或版本","Search package or version","搜尋套件名稱或版本","ཐུམ་བུའམ་པར་གཞི་འཚོལ།","名前またはバージョンを検索","Chercher un paquet ou une version","Buscar paquete o versión","Paket oder Version suchen","Найти пакет или версию","패키지 또는 버전 검색"],
  all: ["全部节点","All nodes","全部節點","ཚིགས་ཚང་མ།","全ノード","Tous","Todos","Alle","Все","전체"],
  local: ["内部节点","Internal","內部節點","ནང་ཁུལ།","内部","Internes","Internos","Intern","Внутренние","내부"],
  other: ["其他节点","Other nodes","其他節點","གཞན།","その他","Autres","Otros","Andere","Прочие","기타"],
  direct: ["直接引入","Direct","直接引入","ཐད་ཀར།","直接","Directes","Directas","Direkt","Прямые","직접"],
  indirect: ["传递依赖","Transitive","間接相依","བརྒྱུད་ནས།","間接","Indirectes","Transitivas","Indirekt","Косвенные","간접"],
  scope: ["筛选节点","Filter nodes","篩選節點","ཚིགས་འདེམས།","ノードを絞り込む","Filtrer les nœuds","Filtrar nodos","Knoten filtern","Фильтр узлов","노드 필터"],
  nodes: ["个节点","nodes","個節點","ཚིགས།","ノード","nœuds","nodos","Knoten","узлов","개 노드"],
  edges: ["条关系","edges","條關係","འབྲེལ་བ།","エッジ","liens","enlaces","Kanten","связей","개 연결"],
  none: ["没有匹配的节点","No results","無相符節點","མ་རྙེད།","該当なし","Aucun résultat","Sin resultados","Keine Treffer","Нет результатов","결과 없음"],
  uses: ["依赖项","Requires","相依套件","རྟེན་བྱ།","依存先","Dépend de","Requiere","Benötigt","Зависит от","의존 대상"],
  used: ["使用方","Used by","使用方","སྤྱོད་མཁན།","利用元","Utilisé par","Usado por","Genutzt von","Используется","사용처"],
  deep: ["含间接关系","Include indirect","含間接關係","བརྒྱུད་འབྲེལ་ཚུད།","間接も含む","Inclure les liens indirects","Incluir indirectas","Indirekte einschließen","Включая косвенные","간접 포함"],
  hint: ["拖动旋转 · 点击节点切换","Drag to rotate · Select a node","拖曳旋轉 · 點選節點切換","འདྲུད་ནས་སྐོར། ཚིགས་འདེམས།","ドラッグで回転・タップで選択","Glisser pour tourner · Choisir un nœud","Arrastra para girar · Elige un nodo","Ziehen zum Drehen · Knoten auswählen","Тяните для поворота · Выберите узел","끌어서 회전 · 노드 선택"],
  empty: ["没有记录到这类关系","No links of this type recorded","未記錄此類關係","འབྲེལ་བ་མེད།","該当する関係なし","Aucun lien de ce type","No hay relaciones de este tipo","Keine solchen Verbindungen","Связей этого типа нет","해당 연결 없음"],
  missing: ["请加载当前工程的 .官网/Dependencies/graph.json","Open this project’s .官网/Dependencies/graph.json","請選取 graph.json","graph.json འདེམས།","graph.json を選択","Ouvrir graph.json","Abrir graph.json","graph.json öffnen","Откройте graph.json","graph.json 열기"],
  basis: ["清单与范围","Scope","清單與範圍","རྒྱ་ཁྱོན།","対象範囲","Périmètre","Alcance","Umfang","Область","범위"],
  verify: ["只读核对","Verify","唯讀檢查","ཞིབ་བཤེར།","読み取り専用の検証","Vérification","Verificación","Prüfung","Проверка","검증"],
  trigger: ["更新时机","Updates","更新時機","གསར་བརྗེ།","更新時期","Mises à jour","Actualización","Aktualisierung","Обновление","업데이트"],
  docs: ["工程资料","Project","專案資料","ལས་གཞི།","プロジェクト","Projet","Proyecto","Projekt","Проект","프로젝트"],
  noLock: ["没有完整锁图，仅展示清单声明。","No complete lock graph available. Showing declarations only.","鎖定圖不完整，僅顯示宣告。","གཏན་འཁེལ་མ་ཚང་། གསལ་བསྒྲགས་ཁོ་ན།","固定情報が不完全なため宣言のみ表示。","Verrouillage incomplet. Déclarations uniquement.","Bloqueo incompleto. Solo declaraciones.","Unvollständige Lockdatei. Nur Deklarationen.","Нет полного графа. Только объявления.","잠금 정보가 불완전하여 선언만 표시합니다."],
  first: ["回到顶部","Top","回到頁首","ཤོག་ངོས་ཀྱི་མགོར་ལོག","ページの先頭へ","Haut de page","Volver al inicio","Zum Seitenanfang","К началу страницы","맨 위로"],
  last: ["到达底部","Bottom","前往頁尾","ཤོག་ངོས་ཀྱི་མཐར་སྐྱོད།","ページの末尾へ","Bas de page","Ir al final","Zum Seitenende","В конец страницы","맨 아래로"],
  out: ["缩小","Zoom out","縮小","ཆུང་གཏོང་།","縮小","Réduire","Reducir","Verkleinern","Уменьшить","축소"],
  in: ["放大","Zoom in","放大","ཆེར་གཏོང་།","拡大","Agrandir","Ampliar","Vergrößern","Увеличить","확대"],
  reset: ["复位","Reset","重設","སླར་གསོ།","リセット","Réinitialiser","Restablecer","Zurücksetzen","Сбросить","초기화"],
  map: ["直连关系预览，左右方向键旋转，加减号缩放，Home 复位","Direct neighbors. Arrow keys rotate, + and − zoom, Home resets.","直連預覽。方向鍵旋轉，加減鍵縮放，Home 重設。","མདའ་རྟགས་ཀྱིས་སྐོར། + − ཆེ་ཆུང་། Home སླར་གསོ།","矢印で回転、＋と−で拡大縮小、Home でリセット","Flèches pour tourner, + et − pour zoomer, Home pour réinitialiser","Flechas para girar, + y − para acercar o alejar, Home para restablecer","Pfeile zum Drehen, + und − zum Zoomen, Home zum Zurücksetzen","Стрелки — поворот, + и − — масштаб, Home — сброс","화살표로 회전, +와 −로 확대 및 축소, Home으로 초기화"],
  details: ["最多展示六个直连节点，完整关系列于图下。","Up to six direct neighbors. See the full list below.","最多顯示六個直連節點，完整清單在下方。","ཐད་ཀར་འབྲེལ་བ་དྲུག་བར་སྟོན། ཐོ་ཚང་མ་གཤམ་དུ་ཡོད།","直接の関係を最大 6 件表示。全件は下の一覧へ。","Jusqu’à six voisins directs. Liste complète ci-dessous.","Hasta seis nodos directos. Lista completa debajo.","Bis zu sechs direkte Nachbarn. Vollständige Liste unten.","До шести соседей. Полный список ниже.","직접 연결된 노드 최대 6개. 전체 목록은 아래에 있습니다."],
  notes: ["按 Gradle 清单静态读取主工程、组件和独立 Example/consumer，包含本地与设备测试依赖。直连从 app 计算。 版本取自 Maven 坐标。未解析传递依赖、构建插件与运行时变体，测试依赖不代表随应用打包。","Gradle declarations cover the host, modules, Example/consumer, and local and device tests. Direct edges start at app. Versions come from Maven coordinates. Transitive dependencies, build plugins and runtime variants are excluded. Test dependencies need not ship with the app.","從 Gradle 清單讀取主程式、元件、Example/consumer 和本機及裝置測試的相依項。直接相依從 app 計算，版本取自 Maven 座標。未解析間接相依、建置外掛或執行變體，測試用套件不一定隨程式打包。","Gradle ཐོ་ནས་གཙོ་བོ་དང་གྲུབ་ཆ། Example/consumer དང་ཚོད་ལྟ་ཚུད། ཐད་ཀར་གྱི་འབྲེལ་བ་ app ནས་རྩི། པར་གཞི་ Maven ནས་ལེན། བརྒྱུད་འབྲེལ་དང་ཁ་སྣོན། འཁོར་སྐྱོད་རིགས་མི་ཚུད། ཚོད་ལྟའི་ཐུམ་བུ་ཚང་མ་མཉམ་དུ་མི་གཏོང་།","Gradle 宣言に基づき、ホスト、コンポーネント、Example/consumer、ローカル・実機テストを含みます。直接依存は app、バージョンは Maven 座標を参照します。推移的依存、ビルドプラグイン、実行時バリアントは対象外です。テスト依存はアプリへの同梱を意味しません。","Les déclarations Gradle couvrent l’application, les composants, Example/consumer et les tests locaux et sur appareil. Les liens directs partent de app et les versions viennent des coordonnées Maven. Les transitives, les plugins de construction et les variantes d’exécution sont exclus. Les dépendances de test ne sont pas forcément livrées.","Las declaraciones Gradle incluyen la aplicación, componentes, Example/consumer y pruebas locales y en dispositivos. Las dependencias directas parten de app y las versiones vienen de Maven. Se excluyen dependencias transitivas, complementos de compilación y variantes de ejecución. Las de prueba no siempre se empaquetan.","Gradle-Deklarationen für App, Komponenten, Example/consumer sowie lokale und Gerätetests. Direkte Bezüge ab app, Versionen aus Maven-Koordinaten. Transitive Abhängigkeiten, Build-Plugins und Laufzeitvarianten fehlen. Testpakete werden nicht zwingend ausgeliefert.","Учтены объявления Gradle для приложения, компонентов, Example/consumer, локальных и аппаратных тестов. Прямые связи идут от app, версии взяты из координат Maven. Транзитивные связи, плагины сборки и варианты запуска не учтены. Тестовые пакеты не всегда входят в приложение.","Gradle 선언에는 앱, 컴포넌트, Example/consumer, 로컬 및 기기 테스트가 포함됩니다. 직접 의존성은 app 기준이며 버전은 Maven 좌표에서 가져옵니다. 전이 의존성, 빌드 플러그인과 실행 변형은 제외됩니다. 테스트 의존성이 앱에 포함된다는 의미는 아닙니다."]
}
const t = key => words[key][prefs.languages.indexOf(document.documentElement.lang)]
function scopeNotes() {
  const source = data.notes || []
  if (!source.length || document.documentElement.lang === 'zh-CN') return source
  const lines = [t('notes')]
  return lines
}
let data, graph, internal, current, mode='declared', side='down', links, matches, selected, copyTimer
const scene = createScene($('map'),name=>choose(name,true))
function badge(node) {
  return graph.versions?.[node] || ''
}
function fit() {
  const el = document.querySelector('h1')
  el.style.fontSize=''
  for(let step=0;step<4 && el.scrollWidth>el.clientWidth;step++) {
    el.style.fontSize=(parseFloat(getComputedStyle(el).fontSize)*el.clientWidth/el.scrollWidth-.65)+'px'
  }
}
function limits() {
  const max = document.documentElement.scrollHeight - innerHeight
  $('jump').hidden=max<=1
  $('first').disabled=scrollY<=1
  $('last').disabled=scrollY>=max-1
}
function translate() {
  document.querySelectorAll('[data-t]:not(.phone-app *)').forEach(el=>el.textContent=t(el.dataset.t))
  for (const key of ['language','theme','map','scope','search','first','last','in','out','reset']) {
    $(key).setAttribute('aria-label', t(key))
    $(key).title=t(key)
  }
  $('search').placeholder=t('search')
  document.querySelector('.legend').title=t('details')
  const locale = document.querySelector('.locale')
  locale.textContent = $('language').querySelector('[lang="' + document.documentElement.lang + '"]').textContent.split(' ').slice(1).join(' ')
  if (graph) {
    // 仅更新说明，避免重建图谱、重置筛选或滚动位置。
    renderStats()
    renderMeta()
    renderLinkLabels()
    if (!matches.length) $('results').textContent=t('none')
    if (!$('related').children.length) $('related').textContent=t('empty')
  }
  fit()
  limits()
}
function setMode(next) {
  mode=next
  graph = next==='resolved' ? data.resolved : data
  internal = new Set(graph.internal || data.internal)
  links = new Map(graph.nodes.map(name=>[name,{up:[],down:[]}]))
  for (const [from,to] of graph.edges) {
    links.get(from).down.push(to)
    links.get(to).up.push(from)
  }
  if (!links.has(current)) {
    const score = name => {
      const {up,down} = links.get(name)
      return (internal.has(name)?5:0) + (up.length && down.length ? 8 : 0) + Math.min(6,up.length+down.length)
    }
    current = graph.nodes.reduce((a,b)=>score(a)>=score(b)?a:b)
  }
  $('scope').value='all'
  $('search').value=''
  $('scope').querySelector('[value=direct]').hidden = !graph.direct
  $('scope').querySelector('[value=indirect]').hidden = !graph.direct || next!=='resolved'
  side = links.get(current).down.length ? 'down':'up'
  refresh()
}
function renderStats() {
  $('resolved').hidden = !data.resolved
  for (const key of ['declared','resolved']) $(key).setAttribute('aria-pressed',String(mode===key))
  $('stats').textContent = `${graph.nodes.length} ${t('nodes')}  ·  ${graph.edges.length} ${t('edges')}`
  $('notes').textContent = [...scopeNotes(),...(!data.resolved?[t('noLock')]:[])].join(' ')
}
function refresh() {
  renderStats()
  filter()
  describe()
}
function button(name) {
  const b = document.createElement('button')
  b.textContent=name
  b.title = [name,badge(name)].filter(Boolean).join(' · ')
  b.onclick=()=>choose(name,true)
  return b
}
function filter() {
  if(!graph) return
  const q = $('search').value.trim().toLowerCase()
  const scope = $('scope').value
  const direct = new Set(graph.direct)
  matches = graph.nodes.filter(name=>{
    if (scope==='local'&&!internal.has(name) || scope==='other'&&internal.has(name)) return false
    if (scope==='direct'&&!direct.has(name)) return false
    if (scope==='indirect'&&(direct.has(name)||!links.get(name).up.length)) return false
    return !q || (name+' '+badge(name)).toLowerCase().includes(q)
  })
  $('total').textContent=matches.length
  selected = null
  const list=$('results')
  list.replaceChildren(...matches.map(name=>{
    const b=button(name)
    b.textContent=''
    const span=document.createElement('span')
    span.textContent=name
    b.append(span)
    if(internal.has(name)) b.className='local'
    if(name===current) { b.setAttribute('aria-current','true');selected=b }
    const small=document.createElement('small')
    small.textContent=links.get(name).down.length+' ↗'
    b.append(small)
    b.onclick=()=>choose(name,false,b)
    return b
  }))
  list.scrollTop=0
  if (selected && !q) {
    list.scrollTop=selected.getBoundingClientRect().top-list.getBoundingClientRect().top-list.clientHeight/2+selected.offsetHeight/2
  }
  if (!matches.length) list.textContent=t('none')
}
function choose(name,fromChart,b) {
  current=name
  if (!links.get(name)[side].length) side=side==='up'?'down':'up'
  if(fromChart) {
    if (!matches.includes(name)) {
      $('search').value=''
      $('scope').value='all'
      filter()
    }
    b=$('results').children[matches.indexOf(name)]
    if(b) {
      const box=$('results').getBoundingClientRect()
      $('results').scrollTop+=b.getBoundingClientRect().top-box.top-box.height/2+b.offsetHeight/2
    }
  }
  selected?.removeAttribute('aria-current')
  selected=b
  selected?.setAttribute('aria-current','true')
  describe()
}
function related(dir) {
  const seen=new Set([current])
  for (const name of seen) {
    for (const item of links.get(name)[dir]) seen.add(item)
    if (!$('deep').checked) break
  }
  seen.delete(current)
  return [...seen]
}
function renderLinkLabels() {
  let visible
  for(const key of ['down','up']) {
    const list=related(key)
    $(key).textContent=t(key==='down'?'uses':'used')+'  '+list.length
    $(key).setAttribute('aria-pressed',String(side===key))
    if (side === key) visible = list
  }
  return visible
}
function showLinks() {
  const list = renderLinkLabels()
  $('related').replaceChildren(...list.map(button))
  if(!list.length) $('related').textContent=t('empty')
  $('related').scrollTop=0
}
function renderMeta() {
  const type=internal.has(current)?'local':'other'
  const spec=data.specs?.find(row=>row.name===current)
  $('meta').textContent=[t(type),badge(current)].filter(Boolean).join(' · ')
  if (spec?.path) {
    const a = document.createElement('a')
    a.href = 'https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo/blob/main/'+spec.path.split('/').map(encodeURIComponent).join('/')
    a.textContent = spec.path+' ↗'
    a.target='_blank'
    a.rel='noopener noreferrer'
    $('meta').append(' · ',a)
  }
}
function describe() {
  clearTimeout(copyTimer)
  $('copy').textContent=t('copy')
  $('name').textContent=current
  renderMeta()
  const {down,up}=links.get(current)
  const list=[{name:current}]
  for(let i=0;i<6;i++) for(const [kind,name] of [['up',up[i]],['down',down[i]]]) {
    if(name && list.length<7 && !list.some(item=>item.name===name)) list.push({kind,name})
  }
  scene(list)
  showLinks()
}
function start(value) {
  if(value?.schemaVersion!==1 || !value.nodes?.length || !Array.isArray(value.internal)) throw Error('Unsupported graph')
  for(const group of [value,value.resolved].filter(Boolean)) {
    const nodes=new Set(group.nodes)
    if (!nodes.size || nodes.size!==group.nodes.length || !group.nodes.every(n=>typeof n==='string') ||
        !group.edges.every(([a,b])=>nodes.has(a)&&nodes.has(b))) throw Error('Invalid edges')
  }
  data=value
  $('notice').hidden=true
  setMode('declared')
  limits()
}
$('copy').onclick=async()=>{
  if(!graph) return
  const raw=JSON.stringify({name:current,mode,version:badge(current),...links.get(current)},null,2)
  try { await navigator.clipboard.writeText(raw) }
  catch { window.prompt(t('copy'),raw);return }
  $('copy').textContent=t('copied')
  clearTimeout(copyTimer)
  copyTimer=setTimeout(()=>$('copy').textContent=t('copy'),1600)
}
for(const key of ['language','theme']) {
  $(key).value=prefs.state[key]
  $(key).onchange=()=>prefs.set(key,$(key).value)
}
for(const key of ['declared','resolved']) $(key).onclick=()=>{if(data && (key==='declared'||data.resolved)) setMode(key)}
for(const key of ['down','up']) $(key).onclick=()=>{if(graph) {side=key;showLinks()}}
$('deep').onchange=()=>{if(graph)showLinks()}
$('scope').onchange=filter
$('search').oninput=filter
$('search').onkeydown=e=>{if(e.key==='Enter') $('results').querySelector('button')?.click()}
$('first').onclick=()=>scrollTo(0,0)
$('last').onclick=()=>scrollTo(0,document.documentElement.scrollHeight)
window.addEventListener('site-language',translate)
window.addEventListener('scroll',limits,{passive:true})
new ResizeObserver(()=>{fit();limits()}).observe(document.body)
$('load').onchange=async e=>{
  try { start(JSON.parse(await e.target.files[0].text())) }
  catch { $('notice').hidden=false }
}
translate()
async function load() {
  if(location.protocol!=='file:') {
    const response=await fetch('./Dependencies/graph.json',{cache:'no-cache'})
    if(!response.ok) throw Error('Missing graph')
    return start(await response.json())
  }
  await new Promise((resolve,reject)=>{
    const script=document.createElement('script')
    script.src='./Dependencies/offline.js'
    script.onload=resolve
    script.onerror=reject
    document.head.append(script)
  })
  start(window.JobsGraph)
}
load().catch(()=>{$('notice').hidden=false})
