package com.example.cardmanager.data.local

import com.example.cardmanager.data.local.dao.CashbackRuleDao
import com.example.cardmanager.data.local.dao.CreditCardDao
import com.example.cardmanager.data.local.entity.CashbackRuleEntity
import com.example.cardmanager.data.local.entity.CreditCardEntity
import com.google.gson.Gson

object MockDataProvider {

    private val gson = Gson()
    private fun kw(vararg words: String): String = gson.toJson(words.toList())

    @Suppress("LongMethod")
    suspend fun seed(cardDao: CreditCardDao, ruleDao: CashbackRuleDao) {
        val cards = listOf(
            CreditCardEntity(bankName = "HSBC", cardNetwork = "Visa",
                annualFee = 800_000, creditLimit = 15_000_000,
                statementDay = 7, gradientStart = "#B71C1C", gradientEnd = "#7B0000"),
            CreditCardEntity(bankName = "VP Stepup", cardNetwork = "Mastercard",
                annualFee = 499_000, freeCondition = "Chi tiêu > 10tr/tháng",
                creditLimit = 150_000_000, statementDay = 20,
                gradientStart = "#1565C0", gradientEnd = "#0D47A1"),
            CreditCardEntity(bankName = "MSB mDigi", cardNetwork = "Mastercard",
                annualFee = 399_000, freeCondition = "Chi tiêu > 3tr",
                creditLimit = 15_000_000, statementDay = 20,
                gradientStart = "#E65100", gradientEnd = "#BF360C"),
            CreditCardEntity(bankName = "Shinhan Basic", cardNetwork = "Visa",
                annualFee = 550_000, freeCondition = "Chi tiêu > 3tr",
                creditLimit = 60_000_000, statementDay = 21,
                gradientStart = "#1B5E20", gradientEnd = "#2E7D32"),
            CreditCardEntity(bankName = "Shinhan Premium", cardNetwork = "Visa",
                annualFee = 550_000, freeCondition = "Chi tiêu > 3tr hoặc > 15tr",
                creditLimit = 60_000_000, statementDay = 21,
                gradientStart = "#004D40", gradientEnd = "#00695C"),
            CreditCardEntity(bankName = "VP Shopee", cardNetwork = "Visa",
                annualFee = 499_000, freeCondition = "Chi tiêu > 4tr",
                creditLimit = 150_000_000, statementDay = 25,
                gradientStart = "#EE4D2D", gradientEnd = "#C0392B"),
            CreditCardEntity(bankName = "MSB Online", cardNetwork = "Visa",
                annualFee = 399_000, freeCondition = "Chi tiêu > 3tr",
                creditLimit = 15_000_000, statementDay = 25,
                gradientStart = "#6A1B9A", gradientEnd = "#4A148C"),
            CreditCardEntity(bankName = "CIMB", cardNetwork = "Visa",
                annualFee = 200_000, freeCondition = "Tổng 3tr, min 400k mỗi danh mục",
                creditLimit = 70_000_000, statementDay = 25,
                gradientStart = "#B71C1C", gradientEnd = "#880E4F"),
            CreditCardEntity(bankName = "SeaBank", cardNetwork = "Visa",
                annualFee = 440_000, freeCondition = "Chi tiêu > 625k/tháng",
                creditLimit = 150_000_000, statementDay = 30,
                gradientStart = "#1A237E", gradientEnd = "#283593"),
            CreditCardEntity(bankName = "VIB Supper", cardNetwork = "AE",
                annualFee = 999_000, creditLimit = 97_200_000, statementDay = 25,
                gradientStart = "#006064", gradientEnd = "#004D40"),
            CreditCardEntity(bankName = "VIB Travel", cardNetwork = "Mastercard",
                annualFee = 1_299_000, creditLimit = 97_200_000, statementDay = 25,
                gradientStart = "#0277BD", gradientEnd = "#01579B"),
            CreditCardEntity(bankName = "MB Ultimate", cardNetwork = "JCB",
                annualFee = 1_000_000, freeCondition = "Chi tiêu 100tr/năm",
                creditLimit = 127_000_000, statementDay = 8,
                gradientStart = "#37474F", gradientEnd = "#263238"),
            CreditCardEntity(bankName = "MAX Card", cardNetwork = "Visa",
                annualFee = 1_000_000, creditLimit = 100_000_000, statementDay = 30,
                gradientStart = "#AD1457", gradientEnd = "#880E4F"),
            CreditCardEntity(bankName = "UOB One", cardNetwork = "Mastercard",
                annualFee = 1_200_000, freeCondition = "Chi tiêu 60tr/năm",
                creditLimit = 219_000_000, statementDay = 10,
                gradientStart = "#1565C0", gradientEnd = "#0277BD"),
            CreditCardEntity(bankName = "Kbank", cardNetwork = "Visa",
                annualFee = 699_000, freeCondition = "Chi tiêu > 40tr/năm",
                creditLimit = 75_100_000, statementDay = 5,
                gradientStart = "#388E3C", gradientEnd = "#1B5E20")
        )

        val ids = cards.map { cardDao.insertCard(it).toInt() }
        val hsbc       = ids[0];  val vpStepup  = ids[1];  val msbMDigi   = ids[2]
        val shinBasic  = ids[3];  val shinPrem  = ids[4];  val vpShopee   = ids[5]
        val msbOnline  = ids[6];  val cimb      = ids[7];  val seaBank    = ids[8]
        val vibSupper  = ids[9];  val vibTravel = ids[10]; val mbUltimate = ids[11]
        val maxCard    = ids[12]; val uobOne    = ids[13]

        val rules = mutableListOf<CashbackRuleEntity>()

        // HSBC
        rules += r(hsbc, "Mua sắm & Ăm thực",
            kw("mua sắm","siêu thị","ăn uống","nhà hàng","café","MCC 5411","MCC 5812","MCC 5814"),
            pct=6.0, max=200_000, min=2_500_000)
        rules += r(hsbc, "Giải trí",
            kw("giải trí","rạp chiếu phim","cinema","MCC 7832"), pct=1.0)

        // VP Stepup
        rules += r(vpStepup, "Trực tuyến (>10tr)",
            kw("shopee","lazada","tiktok shop","online","trực tuyến","MCC 5262"),
            pct=15.0, max=700_000, min=10_000_000)
        rules += r(vpStepup, "Ăn uống (>10tr)",
            kw("ăn uống","nhà hàng","grab food","MCC 5812","MCC 5813"),
            pct=4.0, max=200_000, min=10_000_000)
        rules += r(vpStepup, "Trực tuyến (<10tr)",
            kw("shopee","lazada","online","MCC 5262"), pct=6.0, max=300_000)
        rules += r(vpStepup, "Ăn uống (<10tr)",
            kw("ăn uống","nhà hàng","MCC 5812"), pct=2.0, max=100_000)

        // MSB mDigi
        rules += r(msbMDigi, "Ăm thực",
            kw("ăn uống","nhà hàng","grab food","befood","foody",
               "pizza 4ps","haidilao","manwah","MCC 5812","MCC 5813","MCC 5814"),
            pct=20.0, max=300_000, mcc="5812,5813,5814")

        // Shinhan Basic
        rules += r(shinBasic, "Shopee / Grab / Agoda",
            kw("shopee","grab","agoda","traveloka","MCC 5262"), pct=5.0, min=3_000_000)
        rules += r(shinBasic, "Tất cả (mua 8tr)",
            kw("tất cả"), pct=0.3, max=400_000, min=8_000_000)

        // Shinhan Premium
        rules += r(shinPrem, "Thương mại điện tử",
            kw("shopee","lazada","tiktok shop","tmđt","MCC 5262"), pct=12.0, mcc="5262")
        rules += r(shinPrem, "Điện máy",
            kw("điện máy","thế giới di động","fpt shop","MCC 5732","MCC 5722"),
            pct=12.0, mcc="5732,5722")
        rules += r(shinPrem, "Giáo dục",
            kw("giáo dục","học phí","trường học","khóa học","MCC 8211","MCC 8220"),
            pct=6.0, mcc="8211,8220,8241,8244,8249,8299")
        rules += r(shinPrem, "Y tế / Bệnh viện",
            kw("bệnh viện","phòng khám","thuốc","y tế","MCC 5960","MCC 6300"),
            pct=6.0, mcc="5960,6300,6381,6399")
        rules += r(shinPrem, "Nhà sách",
            kw("nhà sách","fahasa","sách","book","MCC 5942","MCC 5192"),
            pct=6.0, mcc="5942,5192")

        // VP Shopee
        rules += r(vpShopee, "Shopee",
            kw("shopee","MCC 5262"), pct=10.0, max=400_000)
        rules += r(vpShopee, "Siêu thị & Di chuyển",
            kw("siêu thị","coopmart","vinmart","grab","be","MCC 4121","MCC 5411"),
            pct=2.0, max=400_000)

        // MSB Online
        rules += r(msbOnline, "Shopee / Lazada / TikTok / Vé phim",
            kw("shopee","lazada","tiktok","tiktok shop","vé phim","cgv","lotte cinema",
               "MCC 5262","MCC 7832"),
            pct=10.0, max=300_000, mcc="5262,7832")

        // CIMB
        rules += r(cimb, "Di chuyển",
            kw("grab","be","gojek","taxi","MCC 4121"), pct=20.0, max=100_000, mcc="4121")
        rules += r(cimb, "Siêu thị / Cửa hàng tiện lợi",
            kw("siêu thị","circle k","7-eleven","vinmart","coopmart","MCC 5411","MCC 5499"),
            pct=20.0, max=100_000, mcc="5411,5499")
        rules += r(cimb, "Mua sắm trực tuyến",
            kw("shopee","lazada","tiktok","online","MCC 5262"), pct=20.0, max=100_000, mcc="5262")
        rules += r(cimb, "Du lịch",
            kw("agoda","traveloka","klook","booking","vé máy bay","khách sạn",
               "MCC 4511","MCC 4722","MCC 7011"),
            pct=20.0, max=100_000, mcc="4511,4722,7011")
        rules += r(cimb, "Thanh toán định kỳ",
            kw("điện thoại","internet","điện","nước","streaming","MCC 4899","MCC 5815"),
            pct=20.0, max=100_000, mcc="4899,5815")

        // SeaBank
        rules += r(seaBank, "Shopee / Tiki (mua 7tr5)",
            kw("shopee","tiki","MCC 5262"), pct=8.0, max=600_000, min=7_500_000)
        rules += r(seaBank, "Tất cả", kw("tất cả"), pct=0.3)

        // VIB Supper
        rules += r(vibSupper, "Mua sắm & Ăm thực",
            kw("mua sắm","ăn uống","nhà hàng","siêu thị","MCC 5411","MCC 5812"),
            pct=10.0, max=500_000)
        rules += r(vibSupper, "Trực tuyến",
            kw("shopee","lazada","grab","online","MCC 5262"), pct=5.0, max=500_000)

        // VIB Travel
        rules += r(vibTravel, "Chi tiêu nước ngoài",
            kw("nước ngoài","overseas","agoda","booking","airbnb","klook","MCC 4511","MCC 7011"),
            pct=1.0, mcc="4511,7011")

        // MB Ultimate
        rules += r(mbUltimate, "Bảo hiểm",
            kw("bảo hiểm","mbal","mic","mbagri","liberty","chubb","MCC 5960","MCC 6300"),
            pct=10.0, max=400_000, mcc="5960,6300")
        rules += r(mbUltimate, "Y tế",
            kw("bệnh viện","phòng khám","y tế","thuốc","MCC 8011","MCC 8062"),
            pct=10.0, mcc="8011,8062,8021,8031,8041,8042")
        rules += r(mbUltimate, "Giáo dục",
            kw("giáo dục","học phí","khóa học","MCC 8211","MCC 8220"),
            pct=10.0, mcc="8211,8220,8241,8244,8249,8299,8351")

        // MAX Card
        rules += r(maxCard, "Mua sắm / Du lịch / Ăm thực / Giải trí / Trực tuyến",
            kw("shopee","lazada","agoda","grab","ăn uống","nhà hàng","giải trí","online",
               "MCC 5262","MCC 5812","MCC 4511"),
            pct=10.0, max=1_500_000)

        // UOB One
        rules += r(uobOne, "Grab / Vận tải",
            kw("grab","be","gojek","taxi","MCC 4121","MCC 4789"), pct=10.0, mcc="4121,4789")
        rules += r(uobOne, "Streaming / Dịch vụ số",
            kw("apple music","spotify","linkedin","netflix","youtube premium","MCC 4899","MCC 5815"),
            pct=5.0, mcc="4899,5815,5816,5817,5818,5968")
        rules += r(uobOne, "Bảo hiểm (chi tiêu 20tr)",
            kw("bảo hiểm","insurance","MCC 5960"), pct=3.0, min=20_000_000)
        rules += r(uobOne, "Thời trang / Trang sức (30tr)",
            kw("uniqlo","pnj","quần áo","giày dép","trang sức","MCC 5621","MCC 5699"),
            pct=2.0, min=30_000_000)
        rules += r(uobOne, "Tất cả", kw("tất cả"), pct=0.3)

        ruleDao.insertRules(rules)
    }

    private fun r(
        cardId: Int, category: String, keywords: String,
        pct: Double, max: Long = 0, min: Long = 0, mcc: String = ""
    ) = CashbackRuleEntity(
        cardId = cardId, categoryName = category, keywords = keywords,
        cashbackPercent = pct, maxCashbackAmount = max,
        minSpendAmount = min, mccCodes = mcc
    )
}
