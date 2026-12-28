// A pronunciation guide for Kannada script. Expand the inherent "a" only
// when no vowel sign or virama follows. Preserve English names and digits.
const letters = {
  ಕ:"k", ಖ:"kh", ಗ:"g", ಘ:"gh", ಙ:"ng", ಚ:"ch", ಛ:"chh", ಜ:"j", ಝ:"jh", ಞ:"ny",
  ಟ:"t", ಠ:"th", ಡ:"d", ಢ:"dh", ಣ:"n", ತ:"t", ಥ:"th", ದ:"d", ಧ:"dh", ನ:"n",
  ಪ:"p", ಫ:"ph", ಬ:"b", ಭ:"bh", ಮ:"m", ಯ:"y", ರ:"r", ಱ:"r", ಲ:"l", ವ:"v",
  ಶ:"sh", ಷ:"sh", ಸ:"s", ಹ:"h", ಳ:"l", ೞ:"l"
}
const vowels = {
  ಅ:"a", ಆ:"aa", ಇ:"i", ಈ:"ee", ಉ:"u", ಊ:"oo", ಋ:"ru", ೠ:"roo",
  ಎ:"e", ಏ:"e", ಐ:"ai", ಒ:"o", ಓ:"o", ಔ:"au", "ಃ":"h"
}
const signs = {
  "ಾ":"aa","ಿ":"i","ೀ":"ee","ು":"u","ೂ":"oo","ೃ":"ru","ೄ":"roo",
  "ೆ":"e","ೇ":"e","ೈ":"ai","ೊ":"o","ೋ":"o","ೌ":"au","್":""
}
export function reading(value) {
  const text=value.normalize("NFC").replace(/[\u200c\u200d]/g,"")
  let result=""
  for(let i=0;i<text.length;i++){
    const ch=text[i], next=text[i+1]
    if (letters[ch]) {
      result+=letters[ch]
      if(next in signs) result+=signs[text[++i]]
      else result+="a"
    } else if(ch==="ಂ") result+=next && "ಕಖಗಘಚಛಜಝಟಠಡಢತಥದಧ".includes(next) ? "n":"m"
    else if(ch>="೦" && ch<="೯") result+=String(ch.charCodeAt(0)-0xce6)
    else result+=vowels[ch] ?? ch
  }
  return result.charAt(0).toUpperCase()+result.slice(1)
}
