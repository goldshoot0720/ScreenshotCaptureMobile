import SwiftUI

@main
struct ScreenshotCaptureApp: App {
    var body: some Scene { WindowGroup { CaptureRestrictionView() } }
}

private enum CaptureGuide: CaseIterable, Identifiable {
    case buttons, touch, recording
    var id: Self { self }

    var title: String {
        switch self {
        case .buttons: return "按鍵截圖"
        case .touch: return "輔助觸控截圖"
        case .recording: return "螢幕錄製"
        }
    }

    var summary: String {
        switch self {
        case .buttons: return "用裝置按鈕儲存目前畫面"
        case .touch: return "用螢幕上的選單截圖"
        case .recording: return "從控制中心錄下操作過程"
        }
    }

    var steps: String {
        switch self {
        case .buttons:
            return "配備 Face ID 的 iPhone：同時按下側邊按鈕與調高音量按鈕，隨即放開。\n\n沒有主畫面按鈕的 iPad：同時按下頂端按鈕與任一音量按鈕，隨即放開。\n\n配備主畫面按鈕的裝置：同時按下主畫面按鈕與側邊或頂端按鈕，隨即放開。"
        case .touch:
            return "前往「設定」→「輔助使用」→「觸控」，開啟「輔助觸控」。在「自訂最上層選單」加入「截圖」後，即可從螢幕上的輔助觸控選單截圖。"
        case .recording:
            return "開啟控制中心，點「螢幕錄製」，等待倒數後切換到想錄製的畫面。完成時回到控制中心，再點一次錄製按鈕。"
        }
    }

    var symbol: String {
        switch self {
        case .buttons: return "viewfinder"
        case .touch: return "hand.tap"
        case .recording: return "record.circle"
        }
    }

    var tile: Color {
        switch self {
        case .buttons: return Color(red: 0.85, green: 0.91, blue: 0.85)
        case .touch: return Color(red: 0.97, green: 0.91, blue: 0.78)
        case .recording: return Color(red: 0.95, green: 0.88, blue: 0.84)
        }
    }
}

private let forest = Color(red: 0.09, green: 0.24, blue: 0.20)
private let gold = Color(red: 1.0, green: 0.84, blue: 0.51)

struct CaptureRestrictionView: View {
    @Environment(\.colorScheme) private var scheme
    @Environment(\.dynamicTypeSize) private var typeSize
    @State private var expanded: CaptureGuide?
    @State private var showHelp = false

    private var paper: Color {
        scheme == .dark ? Color(red: 0.07, green: 0.11, blue: 0.09) : Color(red: 0.973, green: 0.969, blue: 0.945)
    }
    private var ink: Color {
        scheme == .dark ? Color(white: 0.94) : Color(red: 0.12, green: 0.20, blue: 0.18)
    }
    private var card: Color {
        scheme == .dark ? Color(red: 0.12, green: 0.17, blue: 0.14) : Color(red: 1, green: 0.996, blue: 0.98)
    }

    var body: some View {
        ZStack {
            paper.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    HStack(spacing: 10) {
                        Image(systemName: "camera.viewfinder")
                            .font(.system(size: 21, weight: .medium))
                            .foregroundStyle(gold)
                            .frame(width: 36, height: 36)
                            .background(forest, in: RoundedRectangle(cornerRadius: 11))
                            .accessibilityHidden(true)
                        Text("螢幕擷取").font(.title2.bold()).accessibilityAddTraits(.isHeader)
                        Spacer()
                        Button { showHelp = true } label: {
                            Image(systemName: "questionmark.circle")
                                .font(.title3)
                                .frame(width: 44, height: 44)
                        }
                        .accessibilityLabel("使用說明")
                    }
                    .padding(.bottom, 16)

                    hero
                    sectionTitle("擷取方式")
                    VStack(spacing: 0) {
                        ForEach(CaptureGuide.allCases) { guide in
                            if guide != .buttons { Divider().padding(.horizontal, 16) }
                            guideRow(guide)
                        }
                    }
                    .background(card, in: RoundedRectangle(cornerRadius: 20))
                    .overlay { RoundedRectangle(cornerRadius: 20).strokeBorder(.secondary.opacity(0.23), lineWidth: 1) }

                    sectionTitle("儲存位置")
                    HStack(alignment: .center, spacing: 14) {
                        Image(systemName: "photo.on.rectangle").font(.title2).accessibilityHidden(true)
                        VStack(alignment: .leading, spacing: 4) {
                            Text("照片").font(.headline)
                            Text("儲存的截圖與螢幕錄影可在「照片」中查看。")
                                .font(.subheadline).foregroundStyle(.secondary)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(16)
                    .background(scheme == .dark ? card : Color(red: 0.92, green: 0.94, blue: 0.90), in: RoundedRectangle(cornerRadius: 20))
                }
                .padding(.horizontal, 20)
                .padding(.top, 12)
                .padding(.bottom, 28)
                .frame(maxWidth: 600)
                .frame(maxWidth: .infinity)
            }
        }
        .foregroundStyle(ink)
        .sheet(isPresented: $showHelp) {
            NavigationStack {
                ScrollView {
                    VStack(alignment: .leading, spacing: 20) {
                        helpItem("跨 App 擷取", "iOS 與 iPadOS 由系統管理螢幕擷取。本 App 無法選取或讀取其他 App 的畫面。請使用首頁列出的系統操作。")
                        helpItem("系統音量", "截圖音效與錄製音量由系統管理，本 App 無法調整或還原裝置的系統音量。")
                    }
                    .padding(20)
                    .frame(maxWidth: 600, alignment: .leading)
                    .frame(maxWidth: .infinity)
                }
                .background(paper)
                .foregroundStyle(ink)
                .navigationTitle("使用說明")
                .navigationBarTitleDisplayMode(.inline)
                .toolbar {
                    ToolbarItem(placement: .confirmationAction) { Button("完成") { showHelp = false } }
                }
            }
            .presentationDragIndicator(.visible)
        }
    }

    private var hero: some View {
        HStack(spacing: 12) {
            VStack(alignment: .leading, spacing: 10) {
                Text("系統螢幕擷取")
                    .font(.title.bold()).accessibilityAddTraits(.isHeader)
                Text("請使用內建功能擷取其他 App 的畫面。")
                    .font(.subheadline)
                    .foregroundStyle(Color(white: 0.89))
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            if !typeSize.isAccessibilitySize {
                Image("CaptureCat")
                    .resizable().scaledToFit()
                    .padding(7)
                    .frame(maxWidth: 124)
                    .aspectRatio(1, contentMode: .fit)
                    .overlay {
                        Image(systemName: "viewfinder")
                            .resizable().fontWeight(.ultraLight)
                            .foregroundStyle(gold.opacity(0.55))
                    }
                    .accessibilityHidden(true)
            }
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .foregroundStyle(.white)
        .background(
            LinearGradient(colors: [forest, Color(red: 0.16, green: 0.33, blue: 0.27)], startPoint: .topLeading, endPoint: .bottomTrailing),
            in: RoundedRectangle(cornerRadius: 24)
        )
    }

    private func sectionTitle(_ title: String) -> some View {
        HStack(spacing: 14) {
            Text(title).font(.headline).fixedSize(horizontal: true, vertical: false)
                .accessibilityAddTraits(.isHeader)
            Rectangle().fill(.secondary.opacity(0.24)).frame(height: 1).accessibilityHidden(true)
        }
        .padding(.top, 24).padding(.bottom, 12)
    }

    private func guideRow(_ guide: CaptureGuide) -> some View {
        let isOpen = expanded == guide
        return VStack(alignment: .leading, spacing: 0) {
            Button {
                expanded = isOpen ? nil : guide
            } label: {
                HStack(spacing: 12) {
                    Image(systemName: guide.symbol)
                        .font(.system(size: 21, weight: .medium))
                        .foregroundStyle(forest)
                        .frame(width: 44, height: 44)
                        .background(guide.tile, in: RoundedRectangle(cornerRadius: 12))
                        .accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 3) {
                        Text(guide.title).font(.headline)
                        Text(guide.summary).font(.subheadline).foregroundStyle(.secondary)
                    }
                    Spacer(minLength: 0)
                    Image(systemName: isOpen ? "chevron.up" : "chevron.down")
                        .font(.caption.bold()).foregroundStyle(.secondary)
                        .accessibilityHidden(true)
                }
                .padding(.horizontal, 16).padding(.vertical, 13)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityValue(isOpen ? "已展開" : "已收合")
            if isOpen {
                Text(guide.steps).font(.subheadline)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.horizontal, 16).padding(.bottom, 16)
            }
        }
    }

    private func helpItem(_ title: String, _ detail: String) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title).font(.headline)
            Text(detail).font(.body)
        }
    }
}
