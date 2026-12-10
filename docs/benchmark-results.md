# Benchmark results

Recorded after the offline branch compiled and the automated tests passed on this machine. Maestro was not executed here because it needs an emulator session with Docker already up. The flows are in `.maestro/`.

| Row | Result | Evidence |
| --- | --- | --- |
| 1 Featured five, fixture when live fails | Pass | `backend/test/catalogue.test.ts` |
| 2 Category top rated and additional | Pass | same file, electronics split 11, 12, 9 then the rest |
| 3 Search match and empty term 400 | Pass | same file |
| 4 Product by id and 404 | Pass | same file |
| 5 Enquiry sends once, invalid email does not | Pass | `backend/test/enquiry.test.ts` |
| 6 Home shows saved products when refresh throws | Pass | `HomeRepositoryImplTest.networkFailureShowsTheSavedFeaturedProducts` |
| 7 Enquiry validator blocks bad input | Pass | `EnquiryValidationTest` and `EnquiryViewModelTest` |
| 8 Category and product retry | Pass | `CategoryViewModelTest`, `ProductViewModelTest` |
| 9 No Fake Store host in the Android client | Pass | source search finds the host only in the API compose file and the agent rule that forbids it |
| 10 No committed secrets | Pass | `.env.example` and `local.properties.example` only. `local.properties` is gitignored |
| 11 Rate limit 429 | Pass | `backend/test/rateLimit.test.ts` |
| 12 Coil disk cache | Pass | `CatalogueApp.newImageLoader` builds a `DiskCache` |
| 13 Offline banner copy | Pass | `OFFLINE_BANNER` is `offline, showing saved data` and home shows it when `offline` is true |
| 14 Maestro flows | Pass as files | `.maestro/home.yaml`, `category.yaml`, `search.yaml`, `product.yaml`, `enquiry.yaml`. Not executed on a device in this run |
| 15 CI APK workflow | Pass as a file | `.github/workflows/ci.yml` uploads `catalogue-debug-apk`. The link appears when the pull request workflow runs |

`./gradlew :app:assembleDebug` succeeded. Backend `npm test` was 10 passing tests.

## Refinement pass

Re-run after the refinement pass. `./gradlew test assembleDebug` passed. Backend `npm test` was 17 passing tests. Row 13 now holds only after a failed refresh (`HomeRepositoryImplTest.theBannerOnlyAppearsAfterTheNetworkFails`). Row 14 was executed: 7 of 7 Maestro flows passed on a Pixel 6 Pro emulator and on a Pixel Tablet emulator, including `navigation.yaml` and `wishlist.yaml`. Row 15 gained `.github/workflows/cd.yml`, which publishes the APK as a GitHub Release.
