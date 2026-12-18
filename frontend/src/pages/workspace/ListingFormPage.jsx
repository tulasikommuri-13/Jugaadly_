import { useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import toast from "react-hot-toast";
import { listingApi } from "../../api/listingApi";
import { imageApi } from "../../api/imageApi";
import { CONDITION_GRADES, QUANTITY_UNITS } from "../../constants/enums";
import { getApiError } from "../../utils/apiError";
import { LoadingState, PageTitle } from "../../components/common/ApiState";
import { MapPin, X } from "lucide-react";

const input = "w-full rounded-lg border border-brand-border-strong bg-white px-3 py-2.5 text-sm focus:border-brand-action focus:outline-none focus:ring-2 focus:ring-brand-orange/20";
let placesScriptPromise;
function loadGooglePlaces(apiKey) {
  if (window.google?.maps?.places) return Promise.resolve(window.google.maps.places);
  if (!placesScriptPromise) placesScriptPromise = new Promise((resolve, reject) => {
    const script = document.createElement("script");
    script.src = `https://maps.googleapis.com/maps/api/js?key=${encodeURIComponent(apiKey)}&libraries=places`;
    script.async = true;
    script.onload = () => window.google?.maps?.places ? resolve(window.google.maps.places) : reject(new Error("Google Places did not load"));
    script.onerror = () => reject(new Error("Google Maps could not load"));
    document.head.appendChild(script);
  });
  return placesScriptPromise;
}

export default function ListingFormPage() {
  const { id } = useParams();
  const edit = Boolean(id);
  const navigate = useNavigate();
  const [categories, setCategories] = useState([]);
  const [categoryId, setCategoryId] = useState("");
  const [loading, setLoading] = useState(edit);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
  const [selectedFiles, setSelectedFiles] = useState([]);
  const [existingImages, setExistingImages] = useState([]);
  const [imageBusy, setImageBusy] = useState(null);
  const locationInput = useRef(null);
  const mapsKey = import.meta.env.VITE_GOOGLE_MAPS_API_KEY;
  const [mapsReady, setMapsReady] = useState(false);
  const [form, setForm] = useState({ title:"", description:"", subcategoryId:"", composition:"", dimensions:"", quantityTotal:"", pricePerUnit:"", unit:"KG", conditionGrade:"GOOD", location:"", latitude:"", longitude:"", availableFrom:"", availableUntil:"", pickupDetails:"" });
  const selected = categories.find((category) => String(category.id) === categoryId);
  const set = (key, value) => setForm((current) => ({ ...current, [key]: value }));

  useEffect(() => {
    if (!mapsKey || !locationInput.current) return undefined;
    let autocomplete;
    let listener;
    let active = true;
    loadGooglePlaces(mapsKey).then(() => {
      if (!active || !locationInput.current) return;
      autocomplete = new window.google.maps.places.Autocomplete(locationInput.current, { fields:["formatted_address", "geometry"], types:["geocode"] });
      listener = autocomplete.addListener("place_changed", () => {
        const place = autocomplete.getPlace();
        const point = place.geometry?.location;
        if (!point) { toast.error("Select a suggested address with a mapped location."); return; }
        setForm((current) => ({ ...current, location:place.formatted_address||current.location, latitude:String(point.lat()), longitude:String(point.lng()) }));
      });
      setMapsReady(true);
    }).catch(() => { if (active) setMapsReady(false); });
    return () => { active=false; listener?.remove(); };
  }, [mapsKey, edit, loading]);

  useEffect(() => {
    let active = true;
    listingApi.categories().then(async (rows) => {
      if (!active) return;
      setCategories(rows);
      if (!edit) return;
      try {
        const item = await listingApi.get(id);
        if (!active) return;
        setCategoryId(String(item.categoryId));
        setForm({ title:item.title||"", description:item.description||"", subcategoryId:String(item.subcategoryId), composition:item.composition||"", dimensions:item.dimensions||"", quantityTotal:String(item.quantityTotal), pricePerUnit:item.pricePerUnit==null?"":String(item.pricePerUnit), unit:item.unit, conditionGrade:item.conditionGrade, location:item.location||"", latitude:item.latitude==null?"":String(item.latitude), longitude:item.longitude==null?"":String(item.longitude), availableFrom:item.availableFrom||"", availableUntil:item.availableUntil||"", pickupDetails:item.pickupDetails||"" });
        try { setExistingImages(await imageApi.list(id)); } catch (imageCause) { setError(`Listing loaded, but its saved images could not be loaded: ${getApiError(imageCause)}`); }
      } catch (cause) { setError(getApiError(cause)); }
      finally { if (active) setLoading(false); }
    }).catch((cause) => { if (active) { setError(getApiError(cause)); setLoading(false); } });
    return () => { active = false; };
  }, [edit, id]);

  const submit = async (event) => {
    event.preventDefault(); setSaving(true); setError("");
    const payload = { ...form, subcategoryId:Number(form.subcategoryId), quantityTotal:Number(form.quantityTotal), pricePerUnit:Number(form.pricePerUnit), latitude:form.latitude===""?null:Number(form.latitude), longitude:form.longitude===""?null:Number(form.longitude), availableFrom:form.availableFrom||null, availableUntil:form.availableUntil||null };
    try {
      const listing = edit ? await listingApi.update(id, payload) : await listingApi.create(payload);
      const uploadErrors = [];
      for (const selected of selectedFiles) {
        try { await imageApi.upload(listing.id, selected.file); }
        catch (cause) { uploadErrors.push(getApiError(cause)); }
      }
      toast.success(edit ? "Listing updated" : "Material published");
      if (uploadErrors.length) toast.error(`Listing saved, but image upload failed: ${uploadErrors[0]} You can retry from Edit listing.`);
      selectedFiles.forEach((selected) => URL.revokeObjectURL(selected.preview));
      navigate("/my-listings", { replace:true, state:{ savedId:listing.id } });
    } catch (cause) { setError(getApiError(cause)); }
    finally { setSaving(false); }
  };

  if (loading) return <LoadingState label="Loading listing details"/>;
  const field = (label, name, control, wide=false) => <label key={name} className={`block text-sm font-medium ${wide?"sm:col-span-2":""}`}><span className="mb-1 block">{label}</span>{control}</label>;
  const chooseFiles = (event) => {
    const allowed = ["image/jpeg", "image/png", "image/webp"];
    const next = Array.from(event.target.files || []).filter((file) => allowed.includes(file.type) && file.size <= 5 * 1024 * 1024);
    if (next.length !== (event.target.files || []).length) toast.error("Choose JPEG, PNG or WEBP images up to 5 MB each.");
    setSelectedFiles((current) => [...current, ...next].map((entry) => entry.preview ? entry : ({ file:entry, preview:URL.createObjectURL(entry) })));
    event.target.value = "";
  };
  const removeSelected = (index) => setSelectedFiles((current) => { const target=current[index]; URL.revokeObjectURL(target.preview); return current.filter((_,i)=>i!==index); });
  const removeExisting = async (image) => {
    if (!window.confirm("Delete this listing image?")) return;
    setImageBusy(image.id);
    try { await imageApi.remove(id,image.id); setExistingImages((current)=>current.filter((item)=>item.id!==image.id)); toast.success("Image deleted"); }
    catch (cause) { toast.error(getApiError(cause)); }
    finally { setImageBusy(null); }
  };
  return <section>
    <PageTitle eyebrow="Sell reusable materials" title={edit?"Edit material listing":"Post a material"} description="Published listings appear in the public marketplace when their availability dates and inventory allow requests."/>
    <form onSubmit={submit} className="grid max-w-4xl gap-4 rounded-xl border border-brand-border bg-white p-5 sm:grid-cols-2">
      {error&&<p role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-800 sm:col-span-2">{error}</p>}
      {field("Material title","title",<input required maxLength="180" className={input} value={form.title} onChange={(e)=>set("title",e.target.value)}/>)}
      {field("Category","category",<select required className={input} value={categoryId} onChange={(e)=>{setCategoryId(e.target.value);set("subcategoryId","");}}><option value="">Choose category</option>{categories.map((category)=><option key={category.id} value={category.id}>{category.name}</option>)}</select>)}
      {field("Subcategory","subcategoryId",<select required disabled={!selected?.subcategories?.length} className={input} value={form.subcategoryId} onChange={(e)=>set("subcategoryId",e.target.value)}><option value="">Choose subcategory</option>{(selected?.subcategories||[]).map((sub)=><option key={sub.id} value={sub.id}>{sub.name}</option>)}</select>)}
      {field("Condition","conditionGrade",<select className={input} value={form.conditionGrade} onChange={(e)=>set("conditionGrade",e.target.value)}>{CONDITION_GRADES.map((grade)=><option key={grade} value={grade}>{grade.replaceAll("_"," ")}</option>)}</select>)}
      {field("Material description","description",<textarea required rows="4" className={input} value={form.description} onChange={(e)=>set("description",e.target.value)}/>,true)}
      {field("Composition","composition",<input maxLength="255" className={input} value={form.composition} onChange={(e)=>set("composition",e.target.value)}/>)}
      {field("Dimensions","dimensions",<input maxLength="255" className={input} value={form.dimensions} onChange={(e)=>set("dimensions",e.target.value)}/>)}
      {field("Total available quantity","quantityTotal",<input required type="number" min="0.001" step="0.001" className={input} value={form.quantityTotal} onChange={(e)=>set("quantityTotal",e.target.value)}/>)}
      {field("Unit","unit",<select className={input} value={form.unit} onChange={(e)=>set("unit",e.target.value)}>{QUANTITY_UNITS.map((unit)=><option key={unit}>{unit}</option>)}</select>)}
      {field(`Selling price per ${form.unit}`,"pricePerUnit",<div className="flex items-center rounded-lg border border-brand-border-strong px-3"><span className="text-sm text-brand-muted">₹</span><input required type="number" min="0.01" step="0.01" className="min-w-0 flex-1 px-2 py-2.5 text-sm outline-none" value={form.pricePerUnit} onChange={(e)=>set("pricePerUnit",e.target.value)}/></div>)}
      {field(mapsReady?"Warehouse location (search and select a result)":"Warehouse or material location","location",<input ref={locationInput} required maxLength="255" className={input} value={form.location} onChange={(e)=>set("location",e.target.value)}/>)}
      {field("Latitude (optional)","latitude",<input type="number" min="-90" max="90" step="any" className={input} value={form.latitude} onChange={(e)=>set("latitude",e.target.value)}/>)}
      {field("Longitude (optional)","longitude",<input type="number" min="-180" max="180" step="any" className={input} value={form.longitude} onChange={(e)=>set("longitude",e.target.value)}/>)}
      {field("Available from","availableFrom",<input type="date" className={input} value={form.availableFrom} onChange={(e)=>set("availableFrom",e.target.value)}/>)}
      {field("Last date for sale or pickup","availableUntil",<input type="date" min={form.availableFrom||undefined} className={input} value={form.availableUntil} onChange={(e)=>set("availableUntil",e.target.value)}/>)}
      {field("Pickup instructions","pickupDetails",<textarea rows="3" className={input} value={form.pickupDetails} onChange={(e)=>set("pickupDetails",e.target.value)}/>,true)}
      <div className="rounded-lg border border-dashed border-brand-border-strong bg-brand-page p-4 sm:col-span-2"><label className="block text-sm font-semibold">Material images<input type="file" accept="image/jpeg,image/png,image/webp" multiple onChange={chooseFiles} className="mt-2 block w-full text-sm" aria-describedby="image-upload-status"/></label><p id="image-upload-status" className="mt-2 text-xs text-brand-muted">Images are uploaded through the listing API. Cloudinary credentials are required for storage; listings remain available if image storage is not configured.</p>
        {(existingImages.length>0||selectedFiles.length>0)&&<div className="mt-4 grid grid-cols-2 gap-3 sm:grid-cols-4">{existingImages.map((image)=><figure key={`saved-${image.id}`} className="relative"><img src={image.fileUrl} alt="Listing material" className="h-28 w-full rounded-lg object-cover"/><button type="button" disabled={imageBusy===image.id} onClick={()=>removeExisting(image)} className="absolute right-1 top-1 rounded-full bg-white p-1 text-red-700 shadow" aria-label="Delete image"><X size={15}/></button></figure>)}{selectedFiles.map((image,index)=><figure key={`${image.file.name}-${index}`} className="relative"><img src={image.preview} alt={`Selected ${image.file.name}`} className="h-28 w-full rounded-lg object-cover"/><button type="button" onClick={()=>removeSelected(index)} className="absolute right-1 top-1 rounded-full bg-white p-1 text-red-700 shadow" aria-label="Remove selected image"><X size={15}/></button></figure>)}</div>}
      </div>
      {form.location&&<p className="text-sm sm:col-span-2"><a className="inline-flex items-center gap-1 font-semibold text-brand-action underline" href={`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(form.latitude&&form.longitude?`${form.latitude},${form.longitude}`:form.location)}`} target="_blank" rel="noreferrer"><MapPin size={15}/>Verify location in Google Maps</a></p>}
      <p className="rounded-lg bg-brand-page p-3 text-sm font-semibold sm:col-span-2">Buyer price: ₹{form.pricePerUnit||"—"} / {form.unit}</p>
      <div className="flex gap-2 sm:col-span-2"><button disabled={saving||!categories.length} className="rounded-lg bg-brand-action px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-50">{saving?"Publishing…":edit?"Save changes":"Publish material"}</button><button type="button" onClick={()=>navigate("/my-listings")} className="rounded-lg border border-brand-border-strong px-4 py-2.5 text-sm">Cancel</button></div>
    </form>
  </section>;
}
