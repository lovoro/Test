# Huawei WebView Multi-Profile Test

A small Android diagnostic app for checking AndroidX WebKit MULTI_PROFILE support and whether two named Profiles keep separate cookies.

## Build
GitHub Actions builds a debug APK on each push to master and on manual workflow dispatch. The APK is uploaded as a workflow artifact.

## Test
Install the APK, check the reported WebView provider/version and MULTI_PROFILE status, then run the A/B cookie isolation test. The test writes only synthetic cookies for example.com and does not sign in to any service.
