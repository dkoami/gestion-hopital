import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DetailsHospitalisation } from './details-hospitalisation';

describe('DetailsHospitalisation', () => {
  let component: DetailsHospitalisation;
  let fixture: ComponentFixture<DetailsHospitalisation>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DetailsHospitalisation],
    }).compileComponents();

    fixture = TestBed.createComponent(DetailsHospitalisation);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
