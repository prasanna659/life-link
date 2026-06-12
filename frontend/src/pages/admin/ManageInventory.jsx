import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import api from '../../api/axios'

const BLOOD_GROUPS = ['A_POS','A_NEG','B_POS','B_NEG','AB_POS','AB_NEG','O_POS','O_NEG']

export default function ManageInventory() {
  const [inventory, setInventory] = useState([])
  const { register, handleSubmit, reset, formState: { isSubmitting } } = useForm()

  const load = () => api.get('/inventory').then((res) => setInventory(res.data))
  useEffect(() => { load() }, [])

  const onSubmit = async (data) => {
    await api.put('/inventory/update', { ...data, unitsAvailable: parseInt(data.unitsAvailable) })
    reset()
    load()
  }

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Blood Inventory</h1>
      <form onSubmit={handleSubmit(onSubmit)} className="card mb-6 grid md:grid-cols-3 gap-4 items-end">
        <input className="input-field" placeholder="Hospital" {...register('hospitalName', { required: true })} />
        <input className="input-field" placeholder="City" {...register('city', { required: true })} />
        <select className="input-field" {...register('bloodGroup', { required: true })}>
          {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{bg.replace('_',' ')}</option>)}
        </select>
        <input className="input-field" type="number" placeholder="Units" {...register('unitsAvailable', { required: true })} />
        <input className="input-field" placeholder="Reason" {...register('changeReason')} />
        <button type="submit" className="btn-primary" disabled={isSubmitting}>Update</button>
      </form>
      <div className="overflow-x-auto">
        <table className="w-full card">
          <thead><tr className="border-b"><th className="text-left p-3">Hospital</th><th className="text-left p-3">City</th><th className="text-left p-3">Group</th><th className="text-left p-3">Units</th></tr></thead>
          <tbody>
            {inventory.map((i) => (
              <tr key={i.id} className="border-b">
                <td className="p-3">{i.hospitalName}</td>
                <td className="p-3">{i.city}</td>
                <td className="p-3">{i.bloodGroup?.replace('_',' ')}</td>
                <td className={`p-3 font-medium ${i.unitsAvailable === 0 ? 'text-red-600' : ''}`}>{i.unitsAvailable}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
