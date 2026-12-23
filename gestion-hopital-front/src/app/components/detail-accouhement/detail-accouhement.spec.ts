import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DetailAccouhement } from './detail-accouhement';

describe('DetailAccouhement', () => {
  let component: DetailAccouhement;
  let fixture: ComponentFixture<DetailAccouhement>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DetailAccouhement],
    }).compileComponents();

    fixture = TestBed.createComponent(DetailAccouhement);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
