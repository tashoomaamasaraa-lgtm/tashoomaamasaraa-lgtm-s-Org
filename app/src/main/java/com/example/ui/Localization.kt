package com.example.ui

object Localization {
    private val translations = mapOf(
        "app_title" to mapOf(
            Language.ENGLISH to "Armon Egg Farm",
            Language.AFAAN_OROMOO to "Faarmii Killee Armon",
            Language.AMHARIC to "አርሞን የእንቁላል እርባታ"
        ),
        "app_subtitle" to mapOf(
            Language.ENGLISH to "Premium Organic Eggs & Farm Management System",
            Language.AFAAN_OROMOO to "Mala Gabaa Hanqaaquu fi Bulchiinsa Faarmii",
            Language.AMHARIC to "የኦርጋኒክ እንቁላል ሽያጭ እና የእርባታ ማስተዳደሪያ"
        ),
        "change_picture" to mapOf(
            Language.ENGLISH to "Change Banner",
            Language.AFAAN_OROMOO to "Fakkii Jijjiiri",
            Language.AMHARIC to "ፎቶ ቀይር"
        ),
        "remove_picture" to mapOf(
            Language.ENGLISH to "Remove Banner",
            Language.AFAAN_OROMOO to "Fakkii Haqi",
            Language.AMHARIC to "ፎቶ አስወግድ"
        ),
        "add_picture" to mapOf(
            Language.ENGLISH to "Add Banner",
            Language.AFAAN_OROMOO to "Fakkii Dabali",
            Language.AMHARIC to "ፎቶ ጨምር"
        ),
        "tab_store" to mapOf(
            Language.ENGLISH to "Marketplace",
            Language.AFAAN_OROMOO to "Gabaa",
            Language.AMHARIC to "ገበያ"
        ),
        "tab_store_editor" to mapOf(
            Language.ENGLISH to "Store Editor",
            Language.AFAAN_OROMOO to "Gulaalaa Gabaa",
            Language.AMHARIC to "የገበያ ማስተካከያ"
        ),
        "tab_management" to mapOf(
            Language.ENGLISH to "Farm Monitor",
            Language.AFAAN_OROMOO to "Hordoffii Faarmii",
            Language.AMHARIC to "የእርባታ ክትትል"
        ),
        "tab_admin" to mapOf(
            Language.ENGLISH to "Admin Panel",
            Language.AFAAN_OROMOO to "Bulchiinsa",
            Language.AMHARIC to "አስተዳዳሪ"
        ),
        "tab_settings" to mapOf(
            Language.ENGLISH to "Settings",
            Language.AFAAN_OROMOO to "Sajoo",
            Language.AMHARIC to "ቅንብሮች"
        ),
        "setting_title" to mapOf(
            Language.ENGLISH to "System Settings",
            Language.AFAAN_OROMOO to "Sajoo Sirnaa",
            Language.AMHARIC to "የስርዓት ቅንብሮች"
        ),
        "setting_currency" to mapOf(
            Language.ENGLISH to "Currency Symbol",
            Language.AFAAN_OROMOO to "Mallattoo Maallaqaa",
            Language.AMHARIC to "የገንዘብ ምልክት"
        ),
        "setting_delivery" to mapOf(
            Language.ENGLISH to "Delivery Fee",
            Language.AFAAN_OROMOO to "Kaffaltii Ergaa",
            Language.AMHARIC to "የማድረሻ ክፍያ"
        ),
        "setting_passcode" to mapOf(
            Language.ENGLISH to "Admin Passcode",
            Language.AFAAN_OROMOO to "Koodii Bulchiinsaa",
            Language.AMHARIC to "የአስተዳዳሪ ማለፊያ ቃል"
        ),
        "setting_threshold" to mapOf(
            Language.ENGLISH to "Mortality Warning Threshold (%)",
            Language.AFAAN_OROMOO to "Safartuu Du'aa (%)",
            Language.AMHARIC to "የሟችነት ማስጠንቀቂያ ገደብ (%)"
        ),
        "setting_auto_approve" to mapOf(
            Language.ENGLISH to "Auto-Approve Payments",
            Language.AFAAN_OROMOO to "Kaffaltii Ofiin Mirkaneessi",
            Language.AMHARIC to "ክፍያዎችን በራስ-ሰር አጽድቅ"
        ),
        "setting_merchant_telebirr" to mapOf(
            Language.ENGLISH to "Telebirr Merchant ID",
            Language.AFAAN_OROMOO to "Lak. Telebirr",
            Language.AMHARIC to "የቴሌብር ነጋዴ መለያ"
        ),
        "setting_cbe_account" to mapOf(
            Language.ENGLISH to "CBE Account Number",
            Language.AFAAN_OROMOO to "Lak. Herrega Bankii",
            Language.AMHARIC to "የንግድ ባንክ ሂሳብ ቁጥር"
        ),
        "reset_db" to mapOf(
            Language.ENGLISH to "Reset All System Data",
            Language.AFAAN_OROMOO to "Odeeffannoo Deebisii Jalqabi",
            Language.AMHARIC to "ሁሉንም የስርዓት መረጃዎች ዳግም አስጀምር"
        ),
        "reset_success" to mapOf(
            Language.ENGLISH to "System database has been reset!",
            Language.AFAAN_OROMOO to "Odeeffannoon deebi'ee jira!",
            Language.AMHARIC to "የእርባታው መረጃ ዳግም ተጀምሯል!"
        ),
        "save_settings" to mapOf(
            Language.ENGLISH to "Save Settings",
            Language.AFAAN_OROMOO to "Sajoo Olkaayi",
            Language.AMHARIC to "ቅንብሮቹን አስቀምጥ"
        ),
        "settings_saved" to mapOf(
            Language.ENGLISH to "Settings saved successfully!",
            Language.AFAAN_OROMOO to "Sajoon sirriitti olkaa'ameera!",
            Language.AMHARIC to "ቅንብሮቹ በተሳካ ሁኔታ ተቀምጠዋል!"
        ),
        "add_to_cart" to mapOf(
            Language.ENGLISH to "Add to Cart",
            Language.AFAAN_OROMOO to "Gara Kaartii Dabali",
            Language.AMHARIC to "ወደ ጋሪው አክል"
        ),
        "cart_title" to mapOf(
            Language.ENGLISH to "My Cart",
            Language.AFAAN_OROMOO to "Kaartii Koo",
            Language.AMHARIC to "የእኔ ጋሪ"
        ),
        "cart_empty" to mapOf(
            Language.ENGLISH to "Your cart is empty. Add organic farm eggs from the Marketplace!",
            Language.AFAAN_OROMOO to "Kaartiin keessan duwwaadha. Hanqaaquu gabaarraa dabalaa!",
            Language.AMHARIC to "ጋሪዎ ባዶ ነው። እባክዎ ከገበያ እንቁላል ያክሉ!"
        ),
        "total" to mapOf(
            Language.ENGLISH to "Total",
            Language.AFAAN_OROMOO to "Waliigala",
            Language.AMHARIC to "ጠቅላላ"
        ),
        "checkout" to mapOf(
            Language.ENGLISH to "Proceed to Checkout",
            Language.AFAAN_OROMOO to "Gara Kaffaltiitti Darbi",
            Language.AMHARIC to "ወደ ክፍያ ሂድ"
        ),
        "checkout_title" to mapOf(
            Language.ENGLISH to "Secure Checkout",
            Language.AFAAN_OROMOO to "Kaffaltii Amansiisaa",
            Language.AMHARIC to "አስተማማኝ ክፍያ"
        ),
        "full_name" to mapOf(
            Language.ENGLISH to "Full Name",
            Language.AFAAN_OROMOO to "Maqaa Guutuu",
            Language.AMHARIC to "ሙሉ ስም"
        ),
        "phone_number" to mapOf(
            Language.ENGLISH to "Phone Number (e.g., 0911...)",
            Language.AFAAN_OROMOO to "Lakk Bilbilaa (fkn, 0911...)",
            Language.AMHARIC to "የስልክ ቁጥር (ምሳሌ 0911...)"
        ),
        "delivery_address" to mapOf(
            Language.ENGLISH to "Delivery Address",
            Language.AFAAN_OROMOO to "Teessoo Ergaa",
            Language.AMHARIC to "የማድረሻ አድራሻ"
        ),
        "payment_method" to mapOf(
            Language.ENGLISH to "Payment Method",
            Language.AFAAN_OROMOO to "Mala Kaffaltii",
            Language.AMHARIC to "የክፍያ ዘዴ"
        ),
        "telebirr" to mapOf(
            Language.ENGLISH to "Telebirr",
            Language.AFAAN_OROMOO to "Telebirr",
            Language.AMHARIC to "ቴሌብር"
        ),
        "cbe_birr" to mapOf(
            Language.ENGLISH to "CBE Birr",
            Language.AFAAN_OROMOO to "CBE Birr",
            Language.AMHARIC to "ሲቢኢ ብር"
        ),
        "cash_on_delivery" to mapOf(
            Language.ENGLISH to "Cash on Delivery",
            Language.AFAAN_OROMOO to "Kaffaltii Yoo Hanqaaquu Fudhattan",
            Language.AMHARIC to "ሲደርስ ክፍያ"
        ),
        "payment_instructions_telebirr" to mapOf(
            Language.ENGLISH to "Please send money to our Telebirr Merchant Number: 987654. After sending, enter your Transaction ID below.",
            Language.AFAAN_OROMOO to "Maaloo herrega Telebirr Lakk Daldalaa keenyatti ergaa: 987654. Erga nagahee argattanii booda lakk gurgurtaa as jala galchaa.",
            Language.AMHARIC to "እባክዎ በቴሌብር የነጋዴ ቁጥራችን 987654 ይክፈሉ። ክፍያውን ከፈጸሙ በኋላ የክፍያ መለያ ቁጥሩን (Txn ID) ከታች ያስገቡ።"
        ),
        "payment_instructions_cbe" to mapOf(
            Language.ENGLISH to "Please transfer money to CBE Account: 1000123456789. After transfer, enter your Transaction ID below.",
            Language.AFAAN_OROMOO to "Maaloo herrega CBE Lakk Herrega keenyatti daddabarsaa: 1000123456789. Erga daddabarsitanii booda lakk gurgurtaa as jala galchaa.",
            Language.AMHARIC to "እባክዎ በኢትዮጵያ ንግድ ባንክ ሂሳብ ቁጥር 1000123456789 ያስተላልፉ። ካስተላለፉ በኋላ የክፍያ መለያ ቁጥሩን (Txn ID) ከታች ያስገቡ።"
        ),
        "payment_instructions_cash" to mapOf(
            Language.ENGLISH to "You will pay cash when we deliver the eggs to your location. No advance payment is required.",
            Language.AFAAN_OROMOO to "Kaffaltii maallaqaa hanqaaquu yoo fidnu ni raawwattu. Kaffaltiin dursaa hin barbaachisu.",
            Language.AMHARIC to "እንቁላሎቹን እርስዎ አድራሻ ላይ ስናደርስ በጥሬ ገንዘብ ይከፍላሉ። ቅድመ ክፍያ አያስፈልግም።"
        ),
        "txn_id_label" to mapOf(
            Language.ENGLISH to "Transaction ID (Txn ID)",
            Language.AFAAN_OROMOO to "Eenyummeessa Kaffaltii (Txn ID)",
            Language.AMHARIC to "የክፍያ መለያ ቁጥር (Txn ID)"
        ),
        "txn_id_placeholder" to mapOf(
            Language.ENGLISH to "Enter 10-character code",
            Language.AFAAN_OROMOO to "Lakk herregaa dhuunfaa galchi",
            Language.AMHARIC to "ባለ 10 አሃዝ የክፍያ መለያ ያስገቡ"
        ),
        "validation_error_fields" to mapOf(
            Language.ENGLISH to "Please fill in all details.",
            Language.AFAAN_OROMOO to "Maaloo odeeffannoo guutuu guutaa.",
            Language.AMHARIC to "እባክዎ ሁሉንም መረጃዎች በትክክል ይሙሉ::"
        ),
        "validation_error_txn" to mapOf(
            Language.ENGLISH to "Please enter a valid Transaction ID.",
            Language.AFAAN_OROMOO to "Maaloo eenyummeessa kaffaltii sirrii galchaa.",
            Language.AMHARIC to "እባክዎ ትክክለኛ የክፍያ መለያ ቁጥር ያስገቡ::"
        ),
        "pay_now" to mapOf(
            Language.ENGLISH to "Submit & Confirm Order",
            Language.AFAAN_OROMOO to "Ajaja Ergii Mirkaneessi",
            Language.AMHARIC to "ትዕዛዙን አረጋግጥ"
        ),
        "order_success_title" to mapOf(
            Language.ENGLISH to "Order Submitted!",
            Language.AFAAN_OROMOO to "Ajajni Ergameera!",
            Language.AMHARIC to "ትዕዛዝዎ ተልኳል!"
        ),
        "order_success_desc" to mapOf(
            Language.ENGLISH to "Your order has been submitted successfully and is awaiting verification by the Farm Administrator.",
            Language.AFAAN_OROMOO to "Ajajni keessan milkaa'inaan kan ergame yoo ta'u, mirkaneessa bulchaa faarmii eeggataa jira.",
            Language.AMHARIC to "ትዕዛዝዎ በተሳካ ሁኔታ ተልኳል፤ በእርባታው አስተዳዳሪ እስኪረጋገጥ በመጠባበቅ ላይ ነው።"
        ),
        "order_id" to mapOf(
            Language.ENGLISH to "Order ID",
            Language.AFAAN_OROMOO to "Lakk Ajajaa",
            Language.AMHARIC to "የትዕዛዝ መለያ ቁጥር"
        ),
        "back_to_store" to mapOf(
            Language.ENGLISH to "Back to Marketplace",
            Language.AFAAN_OROMOO to "Gara Gabaatti Deebi'i",
            Language.AMHARIC to "ወደ ገበያ ይመለሱ"
        ),
        "admin_login_title" to mapOf(
            Language.ENGLISH to "Administrator Portal",
            Language.AFAAN_OROMOO to "Bulchiinsa Olaanaa",
            Language.AMHARIC to "የአስተዳዳሪ መግቢያ"
        ),
        "settings_login_title" to mapOf(
            Language.ENGLISH to "System Settings Lock",
            Language.AFAAN_OROMOO to "Sajoo Sirnaa Cufame",
            Language.AMHARIC to "የስርዓት ቅንብሮች መቆለፊያ"
        ),
        "settings_login_desc" to mapOf(
            Language.ENGLISH to "Enter administrator passcode to edit marketplace currency, delivery fees, mortality threshold, and payment credentials.",
            Language.AFAAN_OROMOO to "Gara sajootti deemuuf koodii iccitii galchaa.",
            Language.AMHARIC to "የገበያ ገንዘብን፣ የማድረሻ ክፍያዎችን እና የክፍያ ምስክርነቶችን ለማስተካከል የአስተዳዳሪ የይለፍ ቃል ያስገቡ።"
        ),
        "admin_login_desc" to mapOf(
            Language.ENGLISH to "Enter administrator password to manage orders, catalog prices, and farm batches.",
            Language.AFAAN_OROMOO to "Fayyadama daldalaa mijeessuuf jecha icchitii bulchaa galchaa.",
            Language.AMHARIC to "ትዕዛዞችን፣ የዋጋ ዝርዝሮችን እና የእርባታ ክትትልን ለመቆጣጠር የአስተዳዳሪ የይለፍ ቃል ያስገቡ።"
        ),
        "admin_password_label" to mapOf(
            Language.ENGLISH to "Admin Password",
            Language.AFAAN_OROMOO to "Jecha Icchitii Bulchaa",
            Language.AMHARIC to "የአስተዳዳሪ የይለፍ ቃል"
        ),
        "admin_password_1_label" to mapOf(
            Language.ENGLISH to "First Passcode",
            Language.AFAAN_OROMOO to "Koodii Iccitii 1ffaa",
            Language.AMHARIC to "የመጀመሪያ የይለፍ ቃል"
        ),
        "admin_password_2_label" to mapOf(
            Language.ENGLISH to "Second Passcode",
            Language.AFAAN_OROMOO to "Koodii Iccitii 2ffaa",
            Language.AMHARIC to "ሁለተኛ የይለፍ ቃል"
        ),
        "admin_login_btn" to mapOf(
            Language.ENGLISH to "Unlock Panel",
            Language.AFAAN_OROMOO to "Bani",
            Language.AMHARIC to "ክፍሉን ክፈት"
        ),
        "invalid_password" to mapOf(
            Language.ENGLISH to "Invalid password! Please try again.",
            Language.AFAAN_OROMOO to "Jechi icchitii sirrii miti! Irra deebi'ii yaali.",
            Language.AMHARIC to "የተሳሳተ የይለፍ ቃል! እባክዎ እንደገና ይሞክሩ።"
        ),
        "admin_dashboard" to mapOf(
            Language.ENGLISH to "Farm Dashboard",
            Language.AFAAN_OROMOO to "Gabatee Hordoffii",
            Language.AMHARIC to "የቁጥጥር ሰሌዳ"
        ),
        "admin_total_revenue" to mapOf(
            Language.ENGLISH to "Total Sales",
            Language.AFAAN_OROMOO to "Gurgurtaa Waliigalaa",
            Language.AMHARIC to "ጠቅላላ ሽያጭ"
        ),
        "admin_active_batches" to mapOf(
            Language.ENGLISH to "Active Batches",
            Language.AFAAN_OROMOO to "Kutaalee Jiran",
            Language.AMHARIC to "ያሉ የዶሮ ስብስቦች"
        ),
        "admin_pending_orders" to mapOf(
            Language.ENGLISH to "Pending Orders",
            Language.AFAAN_OROMOO to "Ajajoota Eeggataa Jiran",
            Language.AMHARIC to "መጠባበቂያ ትዕዛዞች"
        ),
        "order_list_title" to mapOf(
            Language.ENGLISH to "Orders & Payments Tracker",
            Language.AFAAN_OROMOO to "Hordoffii Ajaja fi Kaffaltii",
            Language.AMHARIC to "የትዕዛዞች እና የክፍያ ክትትል"
        ),
        "approve_payment" to mapOf(
            Language.ENGLISH to "Approve Payment",
            Language.AFAAN_OROMOO to "Kaffaltii Mirkaneessi",
            Language.AMHARIC to "ክፍያውን አጽድቅ"
        ),
        "reject_payment" to mapOf(
            Language.ENGLISH to "Reject / Cancel",
            Language.AFAAN_OROMOO to "Haqi / Reebbi",
            Language.AMHARIC to "ክፍያውን ሰርዝ"
        ),
        "status_pending" to mapOf(
            Language.ENGLISH to "Pending",
            Language.AFAAN_OROMOO to "Eeggataa Jira",
            Language.AMHARIC to "በመጠባበቅ ላይ"
        ),
        "status_approved" to mapOf(
            Language.ENGLISH to "Paid & Approved",
            Language.AFAAN_OROMOO to "Kaffalamee Mirkanaa'e",
            Language.AMHARIC to "ክፍያው ተረጋግጧል"
        ),
        "status_rejected" to mapOf(
            Language.ENGLISH to "Cancelled",
            Language.AFAAN_OROMOO to "Haqameera",
            Language.AMHARIC to "ተሰርዟል"
        ),
        "management_title" to mapOf(
            Language.ENGLISH to "Active Poultry Monitor",
            Language.AFAAN_OROMOO to "Hordoffii Kutaalee Handaqoo",
            Language.AMHARIC to "ያሉ ዶሮዎች ክትትል"
        ),
        "add_batch_btn" to mapOf(
            Language.ENGLISH to "Record New Batch",
            Language.AFAAN_OROMOO to "Galmee Kutaa Haaraa",
            Language.AMHARIC to "አዲስ ስብስብ መዝግብ"
        ),
        "batch_age" to mapOf(
            Language.ENGLISH to "Age",
            Language.AFAAN_OROMOO to "Umrii",
            Language.AMHARIC to "ዕድሜ"
        ),
        "batch_count" to mapOf(
            Language.ENGLISH to "Initial Count",
            Language.AFAAN_OROMOO to "Baay'ina Jalqabaa",
            Language.AMHARIC to "የመጀመሪያ ብዛት"
        ),
        "batch_feed" to mapOf(
            Language.ENGLISH to "Daily Feed intake",
            Language.AFAAN_OROMOO to "Nyaata Guyyaa (Kg)",
            Language.AMHARIC to "የቀን መኖ ፍጆታ (ኪ.ግ)"
        ),
        "batch_health" to mapOf(
            Language.ENGLISH to "Health Status",
            Language.AFAAN_OROMOO to "Fayyummaa",
            Language.AMHARIC to "የጤና ሁኔታ"
        ),
        "vaccination_date" to mapOf(
            Language.ENGLISH to "Next Vaccination",
            Language.AFAAN_OROMOO to "Talaallii Itti Aanu",
            Language.AMHARIC to "ቀጣይ የክትባት ቀን"
        ),
        "mortality_log" to mapOf(
            Language.ENGLISH to "Mortality Log (Birds)",
            Language.AFAAN_OROMOO to "Lakk Du'a Handaqoo",
            Language.AMHARIC to "የሞቱ ዶሮዎች መዝገብ"
        ),
        "record_mortality" to mapOf(
            Language.ENGLISH to "Report Mortality",
            Language.AFAAN_OROMOO to "Du'a Gabaasi",
            Language.AMHARIC to "ሞት መዝግብ"
        ),
        "add_batch_title" to mapOf(
            Language.ENGLISH to "Add Live Chicken Batch",
            Language.AFAAN_OROMOO to "Galmee Kutaa Handaqoo",
            Language.AMHARIC to "አዲስ የዶሮ ስብስብ ማከያ"
        ),
        "batch_breed_label" to mapOf(
            Language.ENGLISH to "Chicken Breed / Type",
            Language.AFAAN_OROMOO to "Gosa Handaqoo",
            Language.AMHARIC to "የዶሮ ዝርያ"
        ),
        "batch_age_weeks" to mapOf(
            Language.ENGLISH to "Age (Weeks)",
            Language.AFAAN_OROMOO to "Umrii (Torbanitti)",
            Language.AMHARIC to "ዕድሜ (በሳምንት)"
        ),
        "save" to mapOf(
            Language.ENGLISH to "Save Record",
            Language.AFAAN_OROMOO to "Galmeessi",
            Language.AMHARIC to "መዝግብ"
        ),
        "cancel" to mapOf(
            Language.ENGLISH to "Cancel",
            Language.AFAAN_OROMOO to "Haqi",
            Language.AMHARIC to "አቋርጥ"
        ),
        "inventory_title" to mapOf(
            Language.ENGLISH to "Manage Catalog & Pricing",
            Language.AFAAN_OROMOO to "Gatiikaa fi Meeshaalee",
            Language.AMHARIC to "ካታሎግ እና ዋጋ ማስተዳደሪያ"
        ),
        "update_price_btn" to mapOf(
            Language.ENGLISH to "Update Price",
            Language.AFAAN_OROMOO to "Gatii Haaraa Mijeessi",
            Language.AMHARIC to "ዋጋ ቀይር"
        ),
        "units_available" to mapOf(
            Language.ENGLISH to "In Stock",
            Language.AFAAN_OROMOO to "Kuusaa Keessa",
            Language.AMHARIC to "ክምችት"
        ),
        "logout_admin" to mapOf(
            Language.ENGLISH to "Lock Panel",
            Language.AFAAN_OROMOO to "Cufi",
            Language.AMHARIC to "ቁልፍ"
        ),
        "currency" to mapOf(
            Language.ENGLISH to "ETB",
            Language.AFAAN_OROMOO to "ETB",
            Language.AMHARIC to "ብር"
        ),
        "weeks" to mapOf(
            Language.ENGLISH to "weeks",
            Language.AFAAN_OROMOO to "torban",
            Language.AMHARIC to "ሳምንት"
        ),
        "quantity_selector" to mapOf(
            Language.ENGLISH to "Qty",
            Language.AFAAN_OROMOO to "Baay'ina",
            Language.AMHARIC to "ብዛት"
        ),
        "customer_details_title" to mapOf(
            Language.ENGLISH to "Buyer Details",
            Language.AFAAN_OROMOO to "Odeeffannoo Bitataa",
            Language.AMHARIC to "የገዢው መረጃ"
        ),
        "payment_verification_code" to mapOf(
            Language.ENGLISH to "Verification Transaction Code",
            Language.AFAAN_OROMOO to "Koodii Mirkaneessa Kaffaltii",
            Language.AMHARIC to "የክፍያ ማረጋገጫ ቁጥር"
        ),
        "breed_broiler" to mapOf(
            Language.ENGLISH to "Cobb 500 Broiler",
            Language.AFAAN_OROMOO to "Saanqa Handaqoo Cobb 500",
            Language.AMHARIC to "ኮብ 500 ስጋ ዶሮ (ብሮይለር)"
        ),
        "breed_broiler_desc" to mapOf(
            Language.ENGLISH to "Fast-growing, highly efficient premium meat chicken. Ideal for slaughter in 6-8 weeks.",
            Language.AFAAN_OROMOO to "Saffisaan kan guddatu fi foon nagaa sirriiti. Torban 6-8 keessatti qalamuu kan danda'u.",
            Language.AMHARIC to "በፍጥነት የሚያድግ፣ በ6-8 ሳምንታት ውስጥ ለስጋ የሚደርስ ምርጥ ዝርያ።"
        ),
        "breed_kuroiler" to mapOf(
            Language.ENGLISH to "Kuroiler Adapta",
            Language.AFAAN_OROMOO to "Kuroiler Adapta",
            Language.AMHARIC to "ኩሮይለር ድቅል ዶሮ"
        ),
        "breed_kuroiler_desc" to mapOf(
            Language.ENGLISH to "Adaptable, disease-resistant, and high meat yield. Excellent scavenger bird.",
            Language.AFAAN_OROMOO to "Dhibee kan dandamatu, fi dandeettii naannoo olaanaa kan qabu.",
            Language.AMHARIC to "በሽታ የሚቋቋም፣ ከተለያዩ አካባቢዎች ጋር ቶሎ የሚላመድ ከፍተኛ የስጋ ምርት ያለው ዝርያ።"
        ),
        "breed_sasso" to mapOf(
            Language.ENGLISH to "Sasso Premium",
            Language.AFAAN_OROMOO to "Sasso Premium",
            Language.AMHARIC to "ሳሶ ፈረንሳይ ዶሮ"
        ),
        "breed_sasso_desc" to mapOf(
            Language.ENGLISH to "Rustic, tasty meat, slow-growing premium French heritage breed.",
            Language.AFAAN_OROMOO to "Handaqoo Sasso mi'aawaa fi guddina suuta ta'een beekamu.",
            Language.AMHARIC to "ጣፋጭ ስጋ ያለው፣ ረጋ ብሎ የሚያድግ የፈረንሳይ ዝርያ።"
        ),
        "breed_chicks" to mapOf(
            Language.ENGLISH to "Day-Old Meat Chicks",
            Language.AFAAN_OROMOO to "Cuucii Guyyaa Tokkoo",
            Language.AMHARIC to "የአንድ ቀን የስጋ ጫጩቶች"
        ),
        "breed_chicks_desc" to mapOf(
            Language.ENGLISH to "Healthy, fully vaccinated day-old chicks to start your meat farm production.",
            Language.AFAAN_OROMOO to "Cuuciiwwan fayyaalessa fi talaallii jalqabaa fudhatan.",
            Language.AMHARIC to "ጤናማ፣ የመጀመሪያ ክትባት የተከተቡ የአንድ ቀን ጫጩቶች።"
        ),
        "health_good" to mapOf(
            Language.ENGLISH to "Excellent / Healthy",
            Language.AFAAN_OROMOO to "Fayyaalessa",
            Language.AMHARIC to "እጅግ በጣም ጤናማ"
        ),
        "health_monitoring" to mapOf(
            Language.ENGLISH to "Under Treatment",
            Language.AFAAN_OROMOO to "Wal'aansa Jala",
            Language.AMHARIC to "በህክምና ላይ"
        ),
        "health_critical" to mapOf(
            Language.ENGLISH to "Alert / Critical",
            Language.AFAAN_OROMOO to "Yaaddessaa",
            Language.AMHARIC to "አሳሳቢ ሁኔታ"
        ),
        "breed_eggs" to mapOf(
            Language.ENGLISH to "Fresh Organic Eggs (Crate of 30)",
            Language.AFAAN_OROMOO to "Hanqaaquu Haaraa (Kereetii 30)",
            Language.AMHARIC to "ትኩስ የዶሮ እንቁላል (30 ፍሬ)"
        ),
        "breed_eggs_desc" to mapOf(
            Language.ENGLISH to "Freshly collected, nutrient-rich organic farm eggs from our healthy, pasture-raised hens.",
            Language.AFAAN_OROMOO to "Hanqaaquu qe'ee haaraa guurame, handaqoota keenya kan fayyaalessarraa.",
            Language.AMHARIC to "በሜዳ ላይ ካደጉ ጤናማ ዶሮዎቻችን የተሰበሰበ፣ እጅግ አልሚ ምግብ የሆነ ትኩስ እንቁላል።"
        ),
        "breed_brown_eggs" to mapOf(
            Language.ENGLISH to "Premium Brown Eggs (Tray of 15)",
            Language.AFAAN_OROMOO to "Hanqaaquu Booraa (Kereetii 15)",
            Language.AMHARIC to "ፕሪሚየም ቡናማ እንቁላሎች (15 ፍሬ)"
        ),
        "breed_brown_eggs_desc" to mapOf(
            Language.ENGLISH to "Rich in flavor, farm-fresh brown eggs from grain-fed organic layer hens.",
            Language.AFAAN_OROMOO to "Hanqaaquu booraa gosa gaarii ta'an, dhandhama gaarii qaban.",
            Language.AMHARIC to "በተፈጥሮአዊ መኖ ከሚመገቡ የዶሮ ዝርያዎች የተገኙ ጤናማ ቡናማ እንቁላሎች።"
        ),
        "breed_white_eggs" to mapOf(
            Language.ENGLISH to "Selected White Eggs (Tray of 15)",
            Language.AFAAN_OROMOO to "Hanqaaquu Adiitti Filiqi (Kereetii 15)",
            Language.AMHARIC to "ልዩ ነጭ እንቁላሎች (15 ፍሬ)"
        ),
        "breed_white_eggs_desc" to mapOf(
            Language.ENGLISH to "Perfectly washed, uniform white shell eggs, excellent for baking and daily meals.",
            Language.AFAAN_OROMOO to "Hanqaaquu adii qulqulluu fi nyaataaf mijaawaa ta'an.",
            Language.AMHARIC to "ንጽህናቸው የተጠበቀ፣ ለአጠቃቀም ምቹ የሆኑ ልዩ ነጭ የዶሮ እንቁላሎች።"
        ),
        "breed_hatching_eggs" to mapOf(
            Language.ENGLISH to "Fertile Hatching Eggs (Pack of 12)",
            Language.AFAAN_OROMOO to "Killee Cuucii Kessaa Baasu (Kereetii 12)",
            Language.AMHARIC to "ለጫጩት ማራቢያ የሚሆኑ እንቁላሎች (12 ፍሬ)"
        ),
        "breed_hatching_eggs_desc" to mapOf(
            Language.ENGLISH to "High fertility rate hatching eggs collected from our premium breeder stock flocks.",
            Language.AFAAN_OROMOO to "Killee kuusaa talaallii qabani fi cuucii baasuuf dandeettii guddaa qaban.",
            Language.AMHARIC to "ከፍተኛ የመፈልፈል መጠን ያላቸው፣ በዘር የተመረጡ ማራቢያ እንቁላሎች።"
        ),
        "error_no_internet" to mapOf(
            Language.ENGLISH to "No internet connection. Please connect to the internet to place your order.",
            Language.AFAAN_OROMOO to "Hidhanni interneetii hin jiru. Maaloo interneetii qunnamaa.",
            Language.AMHARIC to "የኢንተርኔት ግንኙነት የለም:: እባክዎ ትዕዛዝዎን ለመላክ ከኢንተርኔት ጋር ይገናኙ::"
        ),
        "order_processing" to mapOf(
            Language.ENGLISH to "Processing your secure order, please wait...",
            Language.AFAAN_OROMOO to "Ajaja keessan fudhachaa jirra, maaloo xiqqoo eegaa...",
            Language.AMHARIC to "ትዕዛዝዎ በመከናወን ላይ ነው፥ እባክዎ ይጠብቁ..."
        ),
        "error_api_failure" to mapOf(
            Language.ENGLISH to "Order failed: Network API response error. Please try again.",
            Language.AFAAN_OROMOO to "Ajajni hin milkoofne: Dogoggora interneetii. Maaloo irra deebi'aa yaalaa.",
            Language.AMHARIC to "ትዕዛዙ አልተሳካም፥ የኔትወርክ ስህተት ገጥሟል:: እባክዎ እንደገና ይሞክሩ::"
        ),
        "share_app" to mapOf(
            Language.ENGLISH to "Share App",
            Language.AFAAN_OROMOO to "Appilikeeshinii Qoodi",
            Language.AMHARIC to "መተግበሪያውን ያጋሩ"
        ),
        "share_app_desc" to mapOf(
            Language.ENGLISH to "Share Armon Egg Farm App with others to install and access.",
            Language.AFAAN_OROMOO to "Namoota biraatti qoodaa haa fe'atanii fayyadamaniif.",
            Language.AMHARIC to "ሌሎች እንዲጭኑት እና እንዲጠቀሙበት አርሞን እንቁላል እርባታ መተግበሪያን ያጋሩ::"
        ),
        "backup_restore_title" to mapOf(
            Language.ENGLISH to "Data Backup & Sharing",
            Language.AFAAN_OROMOO to "Daraaraa fi Qoodinsa Ragaa",
            Language.AMHARIC to "የመረጃ መጠባበቂያ እና ማጋራት"
        ),
        "backup_data" to mapOf(
            Language.ENGLISH to "Backup & Share Data",
            Language.AFAAN_OROMOO to "Ragaa Kuusi Qoodi",
            Language.AMHARIC to "መረጃን ያስቀምጡ እና ያጋሩ"
        ),
        "restore_data" to mapOf(
            Language.ENGLISH to "Import / Restore Data",
            Language.AFAAN_OROMOO to "Galchi / Ragaa Deebisi",
            Language.AMHARIC to "መረጃን መልሰው ያስገቡ"
        ),
        "backup_success" to mapOf(
            Language.ENGLISH to "Backup shared successfully!",
            Language.AFAAN_OROMOO to "Kuusaan ragaa milkiin qoodameera!",
            Language.AMHARIC to "መጠባበቂያው በተሳካ ሁኔታ ተጋርቷል!"
        ),
        "restore_success" to mapOf(
            Language.ENGLISH to "Data restored successfully!",
            Language.AFAAN_OROMOO to "Ragaan milkiin deebifameera!",
            Language.AMHARIC to "መረጃው በተሳካ ሁኔታ ተመልሷል!"
        ),
        "restore_failed" to mapOf(
            Language.ENGLISH to "Failed to restore data. Invalid backup file.",
            Language.AFAAN_OROMOO to "Ragaa deebisuun hin dandahamne. Faayila sirrii miti.",
            Language.AMHARIC to "መረጃውን መመለስ አልተቻለም። ልክ ያልሆነ ፋይል ነው::"
        ),
        "cloud_sync_title" to mapOf(
            Language.ENGLISH to "Remote Admin & Cloud Sync",
            Language.AFAAN_OROMOO to "Too'annaa Fi Qunnamtii Kilaawudii",
            Language.AMHARIC to "የርቀት ቁጥጥር እና የደመና ማመሳሰል"
        ),
        "cloud_sync_desc" to mapOf(
            Language.ENGLISH to "Synchronize prices, database, and customer orders in real-time across multiple phones.",
            Language.AFAAN_OROMOO to "Gatiidha, ragaalee fi ajajoota maamiltootaa bilbila baay'ee gidduutti yeroo tokkotti qunnamsiisi.",
            Language.AMHARIC to "ዋጋዎችን፣ መረጃዎችን እና የደንበኞችን ትዕዛዞች በብዙ ስልኮች መካከል በቅጽበት ያመሳስሉ::"
        ),
        "enable_cloud_sync" to mapOf(
            Language.ENGLISH to "Enable Cloud Sync",
            Language.AFAAN_OROMOO to "Qunnamtii Kilaawudii Eegali",
            Language.AMHARIC to "የደመና ማመሳሰልን ያግብሩ"
        ),
        "sync_role" to mapOf(
            Language.ENGLISH to "Device Role / Role",
            Language.AFAAN_OROMOO to "Gahee Bilbilaa",
            Language.AMHARIC to "የስልኩ ሚና"
        ),
        "role_admin" to mapOf(
            Language.ENGLISH to "Admin Controller (Owner)",
            Language.AFAAN_OROMOO to "Too'ataa Olaanaa (Admin)",
            Language.AMHARIC to "አስተዳዳሪ ቁጥጥር (ባለቤት)"
        ),
        "role_customer" to mapOf(
            Language.ENGLISH to "Customer / Client App",
            Language.AFAAN_OROMOO to "Fayyadamaa / Maamila",
            Language.AMHARIC to "ደንበኛ / የደንበኛ መተግበሪያ"
        ),
        "room_id" to mapOf(
            Language.ENGLISH to "Sync Room ID / Channel",
            Language.AFAAN_OROMOO to "Eenyummeessa Kutaa Qunnamtii",
            Language.AMHARIC to "የማመሳሰል ክፍል መታወቂያ"
        ),
        "room_id_desc" to mapOf(
            Language.ENGLISH to "Enter the same Room ID on all devices to link them together.",
            Language.AFAAN_OROMOO to "Bilbiloota wal qunnamsiisuuf Eenyummeessa tokko galchaa.",
            Language.AMHARIC to "ስልኮችን እርስ በእርስ ለማገናኘት ሁሉንም ስልኮች ላይ ተመሳሳይ መታወቂያ ያስገቡ::"
        ),
        "push_config" to mapOf(
            Language.ENGLISH to "Push Prices to Cloud",
            Language.AFAAN_OROMOO to "Gatii gara Kilaawudiitti Ergasi",
            Language.AMHARIC to "የዋጋ ዝርዝሮችን ወደ ደመና ይጫኑ"
        ),
        "push_config_desc" to mapOf(
            Language.ENGLISH to "Upload current prices, settings, and catalog names to clients.",
            Language.AFAAN_OROMOO to "Gatii fi ragaalee ammaa gara maamiltootaatti ol fe'i.",
            Language.AMHARIC to "የአሁኑን ዋጋ፣ መቼቶች እና ስሞችን ለደንበኞች ይጫኑ::"
        ),
        "pull_config" to mapOf(
            Language.ENGLISH to "Pull Prices from Cloud",
            Language.AFAAN_OROMOO to "Gatii Kilaawudii irraa Fudhadhu",
            Language.AMHARIC to "ዋጋዎችን ከደመና ያውርዱ"
        ),
        "pull_config_desc" to mapOf(
            Language.ENGLISH to "Fetch and apply the latest pricing and setup from Admin.",
            Language.AFAAN_OROMOO to "Gatii haaraa too'ataa irraa dhufu fudhuu fi hojiirra oolchi.",
            Language.AMHARIC to "የአሁኑን ዋጋ እና መረጃ ከአስተዳዳሪው ያውርዱ::"
        ),
        "fetch_orders" to mapOf(
            Language.ENGLISH to "Sync & Fetch Orders",
            Language.AFAAN_OROMOO to "Ajajoota Fudhu fi Mirkaneessi",
            Language.AMHARIC to "ትዕዛዞችን ያመሳስሉ እና ያውርዱ"
        ),
        "fetch_orders_desc" to mapOf(
            Language.ENGLISH to "Download and manage orders placed by all client devices.",
            Language.AFAAN_OROMOO to "Ajajoota maamiloota irraa dhufan hunda ol fe'i too'adhu.",
            Language.AMHARIC to "በሌሎች ደንበኞች ስልኮች ላይ የተደረጉ ትዕዛዞችን ያውርዱ እና ያስተዳድሩ::"
        ),
        "sync_success" to mapOf(
            Language.ENGLISH to "Cloud sync completed successfully!",
            Language.AFAAN_OROMOO to "Mirkaneessi kilaawudii milkiin xumurameera!",
            Language.AMHARIC to "የደመና ማመሳሰል በተሳካ ሁኔታ ተጠናቋል!"
        ),
        "sync_failed" to mapOf(
            Language.ENGLISH to "Cloud sync failed. Check internet & try again.",
            Language.AFAAN_OROMOO to "Mirkaneessi kilaawudii hin milkoofne. Interneetii mirkaneessaa.",
            Language.AMHARIC to "የደመና ማመሳሰል አልተሳካም። እባክዎ ኢንተርኔትዎን ያረጋግጡ::"
        ),
        "distribution_mode_title" to mapOf(
            Language.ENGLISH to "App Distribution Mode",
            Language.AFAAN_OROMOO to "Mala Qoodinsa Appilikeeshinii",
            Language.AMHARIC to "የመተግበሪያ ማጋሪያ ሁኔታ"
        ),
        "distribution_mode_desc" to mapOf(
            Language.ENGLISH to "Lock the app into a clean Customer-only mode before sending it to clients. This hides all admin portal entry points.",
            Language.AFAAN_OROMOO to "Gara maamila qofaatti jijjiiri dorgommii daldala keenyaaf. Kun too'annaa admin hunda ni dhoksa.",
            Language.AMHARIC to "መተግበሪያውን ለደንበኞች ከመላክዎ በፊት ወደ ንጹህ የደንበኛ ብቻ ሁነታ ይቆልፉ። ይህም የአስተዳዳሪ መግቢያ በሮችን በሙሉ ይደብቃል።"
        ),
        "mode_full" to mapOf(
            Language.ENGLISH to "Full App (Admin + Customer)",
            Language.AFAAN_OROMOO to "Mala Guutuu (Admin + Maamila)",
            Language.AMHARIC to "ሙሉ መተግበሪያ (አስተዳዳሪ + ደንበኛ)"
        ),
        "mode_customer_only" to mapOf(
            Language.ENGLISH to "Pure Customer App (Hides Admin Gate)",
            Language.AFAAN_OROMOO to "Mala Maamila Qofaa (Cufaa Admin Dhoksa)",
            Language.AMHARIC to "የደንበኛ ብቻ መተግበሪያ (የአስተዳዳሪ በርን ይደብቃል)"
        ),
        "hidden_backdoor_hint" to mapOf(
            Language.ENGLISH to "Tip: In Customer Mode, the Admin can still unlock the panel by tapping the app's title banner ('Armon Egg Farm') 5 times on the home screen.",
            Language.AFAAN_OROMOO to "Gargaarsa: Mala Maamilaa keessatti, Admin galmee bulchiinsaa banuuf maqaa appilikeeshinii ('Faarmii Killee Armon') yeroo 5 tuquu danda'a.",
            Language.AMHARIC to "ፍንጭ፡ በደንበኛ ሁነታ፣ አስተዳዳሪው አሁንም በመተግበሪያው መነሻ ማያ ገጽ ላይ ያለውን የመተግበሪያ ርዕስ ('አርሞን የእንቁላል እርባታ') 5 ጊዜ በመንካት መግቢያውን መክፈት ይችላል።"
        ),
        "admin_tab_web" to mapOf(
            Language.ENGLISH to "Remote Web",
            Language.AFAAN_OROMOO to "Weebii Fagoorru",
            Language.AMHARIC to "የርቀት ድረ-ገጽ"
        ),
        "web_console_title" to mapOf(
            Language.ENGLISH to "Remote Admin Web Console",
            Language.AFAAN_OROMOO to "Too'annaa Weebii Admin Fagoorraa",
            Language.AMHARIC to "የአስተዳዳሪ የርቀት ድረ-ገጽ መቆጣጠሪያ"
        ),
        "web_console_desc" to mapOf(
            Language.ENGLISH to "Control this application and manage client orders remotely from another phone or computer using a web browser!",
            Language.AFAAN_OROMOO to "Hojii fi ajaja killee hunda fagoorraa too'achuf bilbila yookaan kompiutara biraatti fayyadami!",
            Language.AMHARIC to "ይህን መተግበሪያ እና የደንበኞችን ትዕዛዞች ከሌላ ስልክ ወይም ኮምፒውተር በድረ-ገጽ በቀጥታ ይቆጣጠሩ እና ያፅድቁ!"
        ),
        "web_console_instructions" to mapOf(
            Language.ENGLISH to "Instructions:\n1. Click the button below to export/share the 'admin_portal.html' web application file.\n2. Open the file on your computer, tablet, or another phone's web browser (it runs completely offline without hosting!)\n3. Enter your current Room ID to securely access all system settings, edit pricing, log mortalities, and approve customer orders.",
            Language.AFAAN_OROMOO to "Qajeelfama:\n1. Failii 'admin_portal.html' baasuuf/qooduuf as tuqi.\n2. Kompiutara yookaan bilbila biraa irratti bani.\n3. To'annaa hundaaf Room ID kee galchi.",
            Language.AMHARIC to "መመሪያዎች፡\n1. የ'admin_portal.html' የድረ-ገጽ ፋይልን ለማጋራት ከታች ያለውን ቁልፍ ይጫኑ::\n2. በሌላ ስልክ ወይም ኮምፒውተር ላይ ፋይሉን ይክፈቱት (ያለ ምንም ሆስቲንግ ሙሉ በሙሉ ይሰራል!)\n3. ሁሉንም የዋጋ ለውጦች እና ትዕዛዞች ለመቆጣጠር የክፍል መለያዎን (Room ID) ያስገቡ::"
        ),
        "web_console_share_btn" to mapOf(
            Language.ENGLISH to "Share Web Portal HTML File",
            Language.AFAAN_OROMOO to "Web Portal HTML Qoodi",
            Language.AMHARIC to "የድረ-ገጽ መቆጣጠሪያ ፋይልን ያጋሩ"
        ),
        "web_console_copied" to mapOf(
            Language.ENGLISH to "Room ID copied to clipboard!",
            Language.AFAAN_OROMOO to "Room ID kooppii ta'eera!",
            Language.AMHARIC to "የክፍል መለያው (Room ID) ተገልብጧል!"
        )
    )

    fun getText(key: String, lang: Language): String {
        return translations[key]?.get(lang) ?: translations[key]?.get(Language.ENGLISH) ?: key
    }
}
