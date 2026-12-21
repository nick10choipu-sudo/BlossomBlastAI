package vn.tfttinh.app

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {
    private var imageUri: Uri? = null
    private lateinit var preview: ImageView
    private lateinit var stage: EditText
    private lateinit var level: EditText
    private lateinit var gold: EditText
    private lateinit var hp: EditText
    private lateinit var output: TextView

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
            preview.setImageURI(uri)
            preview.visibility = ImageView.VISIBLE
            output.text = "Đã chọn ảnh. Bản MVP hiện chưa có mô hình AI thị giác để tự đọc nội dung ảnh."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(10, 12, 25)
        window.navigationBarColor = Color.rgb(10, 12, 25)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(Color.rgb(10, 12, 25))
        }
        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(body)
        root.addView(scroll, ViewGroup.LayoutParams(-1, -1))
        body.addView(text("TFT TÌNH", 30, Color.CYAN, true))
        body.addView(text("CYBER AI • TRỢ LÝ CHIẾN THUẬT", 13, Color.LTGRAY, true))
        body.addView(text("Chọn ảnh trận đấu và nhập thông tin để nhận gợi ý.", 15, Color.WHITE, false))
        val pick = Button(this).apply { text = "CHỌN ẢNH MÀN HÌNH"; setOnClickListener { imagePicker.launch("image/*") } }
        body.addView(pick)
        preview = ImageView(this).apply {
            visibility = ImageView.GONE
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        body.addView(preview, LinearLayout.LayoutParams(-1, 360))
        stage = field("Giai đoạn, ví dụ 3-2")
        level = field("Cấp độ, ví dụ 6")
        gold = field("Vàng, ví dụ 32")
        hp = field("Máu, ví dụ 58")
        listOf(stage, level, gold, hp).forEach { body.addView(it) }
        body.addView(Button(this).apply {
            text = "PHÂN TÍCH & GỢI Ý"
            setOnClickListener { analyze() }
        })
        output = text("Gợi ý chiến thuật sẽ hiện ở đây.", 16, Color.WHITE, false)
        output.setPadding(14, 18, 14, 18)
        body.addView(output)
        body.addView(text("Bản thử nghiệm dùng quy tắc mẫu; chưa có AI đọc ảnh, dữ liệu Meta trực tiếp hoặc điều khiển game.", 12, Color.LTGRAY, false))
        setContentView(root)
    }

    private fun analyze() {
        val g = gold.text.toString().toIntOrNull()
        val h = hp.text.toString().toIntOrNull()
        val l = level.text.toString().toIntOrNull()
        val tips = mutableListOf("Giai đoạn: ${stage.text.ifBlank { "chưa rõ" }}.")
        if (h != null && h <= 30) tips += "Máu thấp: ưu tiên ổn định đội hình, cân nhắc roll có mục tiêu."
        else if (h != null && h >= 70) tips += "Máu tốt: có thể ưu tiên kinh tế và lên cấp nếu bàn cờ đủ mạnh."
        if (g != null && g >= 50) tips += "Có từ 50 vàng: cân nhắc giữ mốc lãi."
        else if (g != null && g < 20) tips += "Vàng thấp: tránh roll dàn trải."
        if (l != null) tips += "Cấp hiện tại: $l. Đánh giá đội hình và tỷ lệ tướng trước khi roll."
        tips += "Kiểm tra trang bị, lõi công nghệ và đối thủ trước quyết định."
        output.text = "GỢI Ý MVP\n\n• " + tips.joinToString("\n• ") +
            "\n\nẢnh màn hình: " + if (imageUri != null) "đã chọn (chưa được AI đọc)" else "chưa chọn"
    }

    private fun field(hintText: String) = EditText(this).apply {
        hint = hintText
        setHintTextColor(Color.GRAY)
        setTextColor(Color.WHITE)
        setSingleLine(true)
        setBackgroundColor(Color.rgb(27, 35, 58))
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
        setPadding(0, 10, 0, 10)
    }
}