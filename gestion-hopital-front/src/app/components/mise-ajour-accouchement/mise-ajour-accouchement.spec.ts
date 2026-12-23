import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MiseAjourAccouchement } from './mise-ajour-accouchement';

describe('MiseAjourAccouchement', () => {
  let component: MiseAjourAccouchement;
  let fixture: ComponentFixture<MiseAjourAccouchement>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MiseAjourAccouchement],
    }).compileComponents();

    fixture = TestBed.createComponent(MiseAjourAccouchement);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
