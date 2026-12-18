import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { Search } from "lucide-react";
import { listingApi } from "../../api/listingApi";
import { getApiError } from "../../utils/apiError";
import { QUANTITY_UNITS } from "../../constants/enums";
import { EmptyState, ErrorState, LoadingState, PageTitle } from "../../components/common/ApiState";
import MaterialListingCard from "../../components/MaterialListingCard";

const input="w-full rounded-lg border border-brand-border-strong bg-white px-3 py-2.5 text-sm";
const emptyFilters={keyword:"",categoryId:"",subcategoryId:"",condition:"",location:"",minQuantity:"",maxQuantity:"",unit:"",minPrice:"",maxPrice:"",originLatitude:"",originLongitude:"",sort:"createdAt,desc"};

export default function Marketplace(){
  const[params,setParams]=useSearchParams();
  const[categories,setCategories]=useState([]);const[page,setPage]=useState(null);const[loading,setLoading]=useState(true);const[error,setError]=useState("");const[filterError,setFilterError]=useState("");
  const[filters,setFilters]=useState(emptyFilters);
  const selected=categories.find((c)=>String(c.id)===filters.categoryId);
  useEffect(()=>{listingApi.categories().then(setCategories).catch((e)=>setError(getApiError(e)))},[]);
  useEffect(()=>{
    const next={...emptyFilters};for(const key of Object.keys(next))next[key]=params.get(key)|| (key==="sort"?"createdAt,desc":"");
    let active=true;
    Promise.resolve().then(()=>{if(active)setFilters(next)});
    const query={...next,page:Number(params.get("page")||0),size:12};for(const key of Object.keys(query))if(query[key]==="")delete query[key];
    listingApi.search(query).then((result)=>{if(active){setPage(result);setError("")}}).catch((e)=>{if(active)setError(getApiError(e))}).finally(()=>{if(active)setLoading(false)});
    return()=>{active=false};
  },[params]);
  const update=(key,value)=>setFilters((current)=>({...current,[key]:value,...(key==="categoryId"?{subcategoryId:"",...(current.sort==="pricePerUnit,asc"?{sort:"createdAt,desc"}:{})}:{}),...(key==="unit"&&!value?{minQuantity:"",maxQuantity:"",minPrice:"",maxPrice:"",...(current.sort==="pricePerUnit,asc"?{sort:"createdAt,desc"}:{})}:{})}));
  const apply=(event)=>{event.preventDefault();if((filters.minQuantity||filters.maxQuantity||filters.minPrice||filters.maxPrice)&&!filters.unit){setFilterError("Choose a unit before filtering quantity or price.");return}if(filters.sort==="pricePerUnit,asc"&&(!filters.subcategoryId||!filters.unit)){setFilterError("Choose a subcategory and unit to compare lowest prices fairly.");return}if(filters.sort==="distance"&&(!filters.originLatitude||!filters.originLongitude)){setFilterError("Use the nearby button to share your location before sorting by distance.");return}setFilterError("");const next=new URLSearchParams();for(const[key,value]of Object.entries(filters))if(value)next.set(key,value);next.set("page","0");setParams(next)};
  const clear=()=>{setFilters(emptyFilters);setParams({sort:"createdAt,desc",page:"0"})};
  const sortNearby=()=>{if(!navigator.geolocation){setFilterError("Location access is unavailable in this browser.");return}navigator.geolocation.getCurrentPosition(({coords})=>{const nextFilters={...filters,originLatitude:String(coords.latitude),originLongitude:String(coords.longitude),sort:"distance"};setFilters(nextFilters);setFilterError("");const next=new URLSearchParams();for(const[key,value]of Object.entries(nextFilters))if(value)next.set(key,value);next.set("page","0");setParams(next)},()=>setFilterError("Location permission was not granted. You can still filter by city or locality."),{enableHighAccuracy:false,timeout:10000,maximumAge:300000})};
  const goPage=(number)=>{const next=new URLSearchParams(params);next.set("page",String(number));setParams(next)};
  const rows=page?.content||[];const pageNo=page?.number||0;const totalPages=page?.totalPages||0;
  return <div className="mx-auto max-w-7xl">
    <PageTitle eyebrow="Jugaadly marketplace" title="Find reusable materials" description="Compare real listings from businesses in the Jugaadly network."/>
    <form onSubmit={apply} className="mb-7 grid gap-3 rounded-xl border border-brand-border bg-white p-4 sm:grid-cols-2 lg:grid-cols-4">
      <label className="sm:col-span-2"><span className="mb-1 block text-xs font-semibold">Search material</span><span className="flex items-center gap-2 rounded-lg border border-brand-border-strong px-3"><Search size={16}/><input className="min-w-0 flex-1 py-2.5 text-sm outline-none" value={filters.keyword} onChange={(e)=>update("keyword",e.target.value)} placeholder="Name or description"/></span></label>
      <label><span className="mb-1 block text-xs font-semibold">Category</span><select className={input} value={filters.categoryId} onChange={(e)=>update("categoryId",e.target.value)}><option value="">All categories</option>{categories.map((c)=><option value={c.id} key={c.id}>{c.name}</option>)}</select></label>
      <label><span className="mb-1 block text-xs font-semibold">Subcategory</span><select disabled={!selected?.subcategories?.length} className={`${input} disabled:bg-stone-100`} value={filters.subcategoryId} onChange={(e)=>update("subcategoryId",e.target.value)}><option value="">All subcategories</option>{selected?.subcategories?.map((s)=><option value={s.id} key={s.id}>{s.name}</option>)}</select></label>
      <label><span className="mb-1 block text-xs font-semibold">Condition</span><select className={input} value={filters.condition} onChange={(e)=>update("condition",e.target.value)}><option value="">Any condition</option>{["EXCELLENT","GOOD","FAIR","NEEDS_REPAIR"].map((v)=><option value={v} key={v}>{v.replaceAll("_"," ")}</option>)}</select></label>
      <label><span className="mb-1 block text-xs font-semibold">City or locality</span><input className={input} value={filters.location} onChange={(e)=>update("location",e.target.value)} placeholder="Filter by area"/></label>
      <label><span className="mb-1 block text-xs font-semibold">Unit</span><select className={input} value={filters.unit} onChange={(e)=>update("unit",e.target.value)}><option value="">All units</option>{QUANTITY_UNITS.map((v)=><option key={v}>{v}</option>)}</select></label>
      <label><span className="mb-1 block text-xs font-semibold">Minimum total quantity</span><input disabled={!filters.unit} type="number" min="0" step="0.001" className={`${input} disabled:bg-stone-100`} value={filters.minQuantity} onChange={(e)=>update("minQuantity",e.target.value)}/></label>
      <label><span className="mb-1 block text-xs font-semibold">Maximum total quantity</span><input disabled={!filters.unit} type="number" min="0" step="0.001" className={`${input} disabled:bg-stone-100`} value={filters.maxQuantity} onChange={(e)=>update("maxQuantity",e.target.value)}/></label>
      <label><span className="mb-1 block text-xs font-semibold">Minimum price (₹ / unit)</span><input disabled={!filters.unit} type="number" min="0" step="0.01" className={`${input} disabled:bg-stone-100`} value={filters.minPrice} onChange={(e)=>update("minPrice",e.target.value)}/></label>
      <label><span className="mb-1 block text-xs font-semibold">Maximum price (₹ / unit)</span><input disabled={!filters.unit} type="number" min="0" step="0.01" className={`${input} disabled:bg-stone-100`} value={filters.maxPrice} onChange={(e)=>update("maxPrice",e.target.value)}/></label>
      <label><span className="mb-1 block text-xs font-semibold">Sort listings</span><select className={input} value={filters.sort} onChange={(e)=>update("sort",e.target.value)}><option value="createdAt,desc">Recently listed</option><option value="createdAt,asc">Oldest first</option><option disabled={!filters.subcategoryId||!filters.unit} value="pricePerUnit,asc">Lowest unit price (subcategory)</option><option value="availableUntil,asc">Availability deadline</option><option disabled={!filters.originLatitude||!filters.originLongitude} value="distance">Nearest to my location</option></select></label>
      <div className="flex flex-wrap items-end gap-2 lg:col-span-4">{filterError&&<p role="alert" className="w-full text-sm text-red-700">{filterError}</p>}<button type="button" onClick={sortNearby} className="rounded-lg border border-brand-border-strong px-4 py-2.5 text-sm font-semibold">Sort near me</button><button className="rounded-lg bg-brand-action px-4 py-2.5 text-sm font-semibold text-white hover:bg-brand-action-hover">Apply filters</button><button type="button" onClick={()=>{setFilterError("");clear()}} className="rounded-lg border border-brand-border-strong px-4 py-2.5 text-sm font-semibold">Clear filters</button></div>
    </form>
    {loading?<LoadingState label="Loading marketplace listings"/>:error?<ErrorState message={error} onRetry={()=>setParams(new URLSearchParams(params))}/>:rows.length===0?<EmptyState title="No matching listings" detail="Try adjusting the category, location, or price filters."/>:<>
      <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">{rows.map((item)=><MaterialListingCard key={item.id} item={item}/>)}</div>
      <div className="mt-6 flex items-center justify-center gap-4"><button disabled={pageNo<=0} onClick={()=>goPage(pageNo-1)} className="rounded-lg border border-brand-border-strong px-4 py-2 text-sm disabled:opacity-40">Previous</button><span className="text-sm text-brand-muted">Page {pageNo+1} of {Math.max(totalPages,1)}</span><button disabled={pageNo+1>=totalPages} onClick={()=>goPage(pageNo+1)} className="rounded-lg border border-brand-border-strong px-4 py-2 text-sm disabled:opacity-40">Next</button></div>
    </>}
  </div>;
}
