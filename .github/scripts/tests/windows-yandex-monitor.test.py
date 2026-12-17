import importlib.util, unittest
from pathlib import Path
from datetime import datetime,timezone,timedelta
spec=importlib.util.spec_from_file_location('monitor',Path(__file__).parents[1]/'windows-yandex-monitor.py');m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
class MonitorTest(unittest.TestCase):
 def setUp(self):
  self.now=datetime(2026,12,17,20,tzinfo=timezone.utc)
  self.p={'schema':1,'vendorVersion':'5.132.0','state':'failed','updatedAt':(self.now-timedelta(minutes=40)).isoformat(),'reasonCode':'PLAYER_LAYOUT_CHANGED'}
  self.c={'schema':1,'purpose':'celikom-windows-yandex-official-baselines','minimumCompanionVersion':'0.24.91','builds':[{'version':'5.131.0.r22544793','exeSha256':'a'*64,'asarSha256':'b'*64,'status':'verified'}]}
 def test_global_failure_does_not_depend_on_any_device_report(self):
  s=m.snapshot('5.132.0',self.p,self.c,self.now);self.assertEqual(s['pipelineState'],'failed');self.assertEqual(s['reasonCode'],'PLAYER_LAYOUT_CHANGED');self.assertTrue(s['schedulerLate']);self.assertEqual(s['lastReadyVersion'],'5.131.0.r22544793')
 def test_new_vendor_cannot_inherit_old_ready(self):
  self.p.update(state='ready',vendorVersion='5.131.0');s=m.snapshot('5.132.0',self.p,self.c,self.now);self.assertEqual(s['pipelineState'],'discovered')
 def test_verified_exact_version_is_ready(self):
  self.c['builds'].append({**self.c['builds'][0],'version':'5.132.0.r22696840'});s=m.snapshot('5.132.0',self.p,self.c,self.now,'0.24.91');self.assertEqual(s['pipelineState'],'ready');self.assertEqual(s['reasonCode'],'');self.assertFalse(s['schedulerLate'])
 def test_compatibility_is_not_published_before_required_companion(self):
  self.c['builds'].append({**self.c['builds'][0],'version':'5.132.0.r22696840'})
  s=m.snapshot('5.132.0',self.p,self.c,self.now,'0.24.90');self.assertEqual(s['pipelineState'],'waiting_celikom');self.assertEqual(s['reasonCode'],'')
 def test_malformed_and_future_remote_data_rejected(self):
  for k,v in [('updatedAt',(self.now+timedelta(days=1)).isoformat()),('reasonCode','<script>')]:
   p={**self.p,k:v}
   with self.assertRaises(ValueError):m.snapshot('5.132.0',p,self.c,self.now)
if __name__=='__main__':unittest.main()
