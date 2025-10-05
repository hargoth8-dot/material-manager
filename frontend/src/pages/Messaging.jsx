import { useEffect, useState } from 'react'

export default function Messaging(){
  const [ok, setOk] = useState(false)
  useEffect(() => {
    fetch('/msg/api/info')          // <-- au lieu de http://localhost:8081/...
      .then(r => r.json())
      .then(() => setOk(true))
      .catch(console.error)
  }, [])
  return (
    <div>
      <h2>Messages</h2>
      <p>{ok ? 'Le service messaging répond.' : 'En attente de la réponse du back...'}</p>
    </div>
  )
}
