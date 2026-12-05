# Bugs Log

## Bug 1: Integer division se match % galat aaya

**Reproduce:** SkillMatcher.matchPercentage mein `* 100.0` ki jagah `* 100`
likha. JD mein 3 skills, resume se 1 match.

**Find:** Output 33.0 aaya, expected 33.33. Har step ka type dekha:
countMatched() int deta hai, int * 100 bhi int, int / int bhi int,
isliye decimal kat gaya.

**Fix:** `* 100.0` kiya taaki calculation double mein ho.

**Seekh:** Percentage ya ratio nikalte waqt kam se kam ek operand double
rakho. Aur test mein aise numbers lo jinka division poora na ho.

## Bug 2: Naya parser banaya par kaam nahi kiya

**Reproduce:** TxtResumeParser class banayi lekin ResumeParserFactory
ke PARSERS array mein nahi jodi. notes.txt par parser nahi mila.

**Find:** Error message "Is file type ka parser nahi hai: notes.txt".
Factory sirf array ke parsers mein dhundhti hai, nayi class ka usse
pata hi nahi.

**Fix:** PARSERS array mein new TxtResumeParser() jodi.

**Seekh:** Naya parser banane ke baad factory mein register karna
zaroori hai. (Spring mein ye kaam apne aap hota hai, aage dekhenge.)

## Bug 3: Overloading mein purani method delete ho gayi

**Reproduce:** TextCleaner mein naya clean(String, boolean) purane
clean(String) ki jagah paste kiya.

**Find:** Build error "required: String,boolean found: String".
Error KeywordExtractor mein aaya, jahan clean(text) call hota hai.

**Fix:** Dono methods ek saath rakhe.

**Seekh:** Overloading mein purani method hatate nahi, nayi add karte
hain. Method badalne se pehle dekho use kaun call karta hai
(IntelliJ: Alt+F7).

## Bug 4: Exception khali catch mein gayab ho gayi

**Reproduce:** loadResumeBad() mein catch (Exception e) { } khali rakha.
File nahi mili par program chalta raha.

**Find:** Output mein text khali aaya aur koi error nahi. Pata tab chala
jab dekha ki method sirf "" return kar raha hai, wajah kahin nahi dikhi.

**Fix:** catch hata diya, exception ko upar jane diya. Agar pakadna
zaroori ho toh kam se kam log karo aur dobara throw karo.

**Seekh:** Khali catch kabhi nahi likhna. Error chhupane se wo
gayab nahi hota, sirf dhundhna mushkil ho jata hai.

## Bug 5: Exception chain mein cause bhool gaye

**Reproduce:** parseResumeBad() mein new ParsingException(msg) likha,
original IOException (e) pass nahi kiya.

**Find:** rootCause() ne ParsingException hi diya, asli NoSuchFileException
nahi mila. Asli wajah (file nahi mili) chain se gayab.

**Fix:** new ParsingException(msg, e) likha.

**Seekh:** Exception wrap karte waqt hamesha original ko cause ke
roop mein pass karo.

## Bug 6: Map.get() se NullPointerException

**Reproduce:** freq.put(w, freq.get(w) + 1) likha. Pehle keyword par crash.

**Find:** Stack trace mein NullPointerException, line wahi jahan get() hai.
get() na milne par null deta hai, aur null + 1 nahi hota (unboxing).

**Fix:** freq.getOrDefault(w, 0) + 1

**Seekh:** Map.get() ka jawab null ho sakta hai, hamesha sochna.

## Bug 7: Loop mein remove karne se element chhoot gaya (bina error)

**Reproduce:** for-each loop ke andar list.remove(s) kiya, doosre aakhri
element par.

**Find:** Koi exception nahi aayi. visited list dekhi toh aakhri element
dekha hi nahi gaya tha.

**Fix:** Iterator.remove() ya list.removeIf(...) use karo.

**Seekh:** Loop ke dauran list mat badlo. Ye bug kabhi error deta hai
(ConcurrentModificationException), kabhi chup rehta hai.

## Bug 8: equals likha par hashCode bhool gaye

**Reproduce:** EqualsDemo mein BadSkill, sirf equals() override kiya.

**Find:** HashSet mein do "same" objects ka size 2 aaya, contains false.
Koi error nahi, sirf galat jawab.

**Fix:** equals aur hashCode dono same fields par likhe.

**Seekh:** Dono ek saath override karo, warna HashSet/HashMap toot jate hain.

## Bug 9: List.remove(int) aur remove(Object) mein confusion

**Reproduce:** List<Integer> par remove(1) aur remove(Integer.valueOf(10)).

**Find:** Pehle ne index 1 hataya, doosre ne value 10.

**Seekh:** Integer list mein remove(Integer.valueOf(x)) likho jab value hatani ho.

## Bug 10: Optional.get() bina check kiye

**Reproduce:** r.findSkill("docker").get() jab docker resume mein nahi tha.

**Find:** NoSuchElementException. Optional khali tha aur get() ne seedha
crash kar diya. Yaani null ka darr bas naam badal ke wapas aa gaya.

**Fix:** map(...).orElse(...) ya orElseThrow(apni exception).

**Seekh:** get() ki jagah orElse, orElseGet, orElseThrow ya ifPresent.

## Bug 11: Collectors.toMap mein duplicate key

**Reproduce:** List mein "java" do baar tha, toMap(naam, level) chalaya.

**Find:** IllegalStateException "Duplicate key java". toMap bina merge
function ke duplicate nahi sambhalta.

**Fix:** Teesra argument diya: Math::max (zyada level rakho).

**Seekh:** Jahan duplicate ho sakte hon wahan toMap mein merge function do.

## Bug 12: sorted() aise type par jo Comparable nahi

**Reproduce:** Stream.of(new Object(), new Object()).sorted().toList()

**Find:** ClassCastException. sorted() bina argument ke elements ko
Comparable maanta hai, Object nahi hai.

**Fix:** sorted(Comparator...) do, ya class ko Comparable banao.

**Seekh:** Apni class ko sort karna ho toh Comparable lagao ya
Comparator do.

## Bug 13: Integer ko == se compare kiya

**Reproduce:** Integer c = 1000, d = 1000; c == d

**Find:** false aaya, jabki 127 ke liye true aata hai. Java -128 se 127
ke Integer objects cache karti hai, uske upar naye object bante hain
aur == address compare karta hai.

**Fix:** c.equals(d)

**Seekh:** Wrapper types (Integer, Long) aur String ko equals() se
compare karo, == se nahi.

## Bug 14: Cache stampede (get phir put, computeIfAbsent ki jagah)

**Reproduce:** SafeCache.get mein cache.get(key), null ho toh loader
chalao aur cache.put(key, v). 30 threads ek saath, same key.

**Find:** loads = 30 aaya, 1 hona chahiye tha. Sab threads ne ek saath
dekha ki key nahi hai aur sabne loader chala diya (check-then-act).

**Fix:** cache.computeIfAbsent(key, k -> loader.apply(k)), jo atomic hai.

**Seekh:** ConcurrentHashMap ke alag-alag get aur put milke atomic nahi.
Compound kaam ke liye computeIfAbsent, merge jaise methods use karo.
