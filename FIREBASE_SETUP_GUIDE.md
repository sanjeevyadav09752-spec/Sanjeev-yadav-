# Sanjeev Video TV — Firebase Setup Guide (हिंदी व English)

आपने शुरुआती संवाद में Firebase सेटअप को अस्वीकार किया था, इसलिए ऐप अभी **स्थानीय ऑफ़लाइन/लोकल बैकएंड (Room + DataStore + Media3 ExoPlayer)** पर पूरी तरह काम कर रहा है — कोई क्रैश नहीं होगा और सभी फ़ीचर्स (एडमिन सेटअप, वीडियो अपलोड, लाइव स्ट्रीमिंग, लाइक, कमेंट, सब्सक्राइब, डाउनलोड अनुमति) तुरंत चलते हैं।

यदि आप भविष्य में क्लाउड सिंक के लिए **Firebase Authentication, Cloud Firestore और Firebase Storage** जोड़ना चाहते हैं, तो नीचे दिए गए चरणों का पालन करें:

## 1. Firebase प्रोजेक्ट बनाएं
1. [Firebase Console](https://console.firebase.google.com/) पर जाएं और नया प्रोजेक्ट बनाएं (उदा. `Sanjeev Video TV`)।
2. **Android App जोड़ें** पर क्लिक करें और पैकेज नाम दर्ज करें:
   - Package Name (`applicationId`): `com.aistudio.sanjeevvideotv.krqmwx`
3. डाउनलोड की गई `google-services.json` फ़ाइल को प्रोजेक्ट के `/app/google-services.json` फ़ोल्डर में रखें।

## 2. Firebase सेवाएं सक्षम करें
1. **Authentication** → Sign-in method में **Google Sign-In** या **Email/Password** चालू करें।
2. **Cloud Firestore** → नया डेटाबेस बनाएं।
3. **Firebase Storage** → Storage बकेट चालू करें।

## 3. Security Rules (सुरक्षा नियम) तैनात करें
इस प्रोजेक्ट के रूट फ़ोल्डर में पहले से तैयार सुरक्षित नियम शामिल हैं:
- `firestore.rules` — केवल सत्यापित चैनल मालिक (`/admins/{uid}`) को वीडियो अपलोड, लाइव स्ट्रीम प्रबंधन और डाउनलोड अनुमति बदलने देता है। साधारण यूज़र्स केवल वीडियो देख, लाइक, कमेंट और सब्सक्राइब कर सकते हैं।
- `storage.rules` — केवल एडमिन को `/videos/**` और `/thumbnails/**` पर वीडियो/थंबनेल अपलोड करने की अनुमति देता है।

## 4. `app/build.gradle.kts` में Firebase निर्भरताएं चालू करें
`app/build.gradle.kts` में टिप्पणी (comment) की गई Firebase लाइब्रेरी को अनकमेंट करें:
- `implementation(platform(libs.firebase.bom))`
- `implementation(libs.firebase.firestore)`
- `implementation(libs.firebase.auth)`
- `implementation("com.google.firebase:firebase-storage")`
