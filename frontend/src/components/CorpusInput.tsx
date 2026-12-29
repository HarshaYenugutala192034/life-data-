import React, { useState } from 'react'

// Short excerpts from the linked Wikipedia articles, by their contributors.
const corpus = '1950 से भारत एक संघीय गणराज्य है।\nभारत एक तेज़ी से बढ़ती हुई प्रमुख अर्थव्यवस्था और सूचना प्रौद्योगिकी सेवाओं का केंद्र बन गया है।\n\nಭಾರತವು ಭಾರತೀಯ ಉಪಖಂಡದ ಬಹುಪಾಲು ಪ್ರದೇಶವನ್ನು ಒಳಗೊಂಡಿದೆ. ಭಾರತದ ಭೌಗೋಳಿಕ ಸ್ವರೂಪವನ್ನು ರೂಪಿಸಿದ ಪ್ರಮುಖ ಭೂವೈಜ್ಞಾನಿಕ ಪ್ರಕ್ರಿಯೆಗಳು ಸುಮಾರು ಏಳು ಕೋಟಿ ವರ್ಷಗಳ ಹಿಂದೆ ಆರಂಭವಾದವು.'

export function CorpusInput({ onChange }: { onChange: (text: string, source: string) => void }) {
  const [source, setSource] = useState('personal')
  const [custom, setCustom] = useState('')
  return <div className="space-y-2 border-t border-slate-100 pt-3">
    <label className="block text-xs font-medium text-slate-600">Text source
      <select className="input-field mt-1" value={source} onChange={e => {
        const s = e.target.value; setSource(s); onChange(s === 'wiki' ? corpus : s === 'custom' ? custom : '', s)
      }}>
        <option value="personal">Personal notes</option>
        <option value="wiki">Indian-language Wikipedia excerpts</option>
        <option value="custom">Custom text</option>
      </select>
    </label>
    {source === 'wiki' && <p className="text-xs text-slate-500">
      Excerpts by Wikipedia contributors · <a className="underline" href="https://hi.wikipedia.org/wiki/भारत">Hindi</a> ·
      {' '}<a className="underline" href="https://kn.wikipedia.org/wiki/ಭಾರತ">Kannada</a> ·
      {' '}<a className="underline" href="https://creativecommons.org/licenses/by-sa/4.0/">CC BY-SA 4.0</a>
    </p>}
    {source === 'custom' && <textarea className="input-field" rows={4} maxLength={2000} value={custom}
      placeholder="Paste text to analyze" onChange={e => { setCustom(e.target.value); onChange(e.target.value, 'custom') }} />}
  </div>
}
